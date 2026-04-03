/*
 * Copyright 2024-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.cloud.ai.dataagent.service.graph;

import com.alibaba.cloud.ai.dataagent.common.enums.TextType;
import com.alibaba.cloud.ai.dataagent.workflow.node.PlannerNode;
import com.alibaba.cloud.ai.dataagent.dto.GraphRequest;
import com.alibaba.cloud.ai.dataagent.service.graph.Context.MultiTurnContextManager;
import com.alibaba.cloud.ai.dataagent.service.graph.Context.StreamContext;
import com.alibaba.cloud.ai.dataagent.vo.GraphNodeResponse;
import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.StateSnapshot;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

import static com.alibaba.cloud.ai.dataagent.common.constant.Constant.*;

@Slf4j
@Service
public class GraphServiceImpl implements GraphService {

    /** 编译后的图结构，用于存储和管理编译后的计算图 */
    private final CompiledGraph compiledGraph;

    /** 执行器服务，用于管理和执行异步任务 */
    private final ExecutorService executor;


    /**
     * 存储流上下文信息的线程安全映射表
     * 该字段用于维护字符串标识符与对应流上下文(StreamContext)之间的映射关系，
     * 使用ConcurrentHashMap确保在多线程环境下的线程安全性，避免并发访问时的数据竞争问题。
     */
    private final ConcurrentHashMap<String, StreamContext> streamContextMap = new ConcurrentHashMap<>();
    private final MultiTurnContextManager multiTurnContextManager;

    // 构造方法：依赖注入 StateGraph、线程池、多轮上下文管理器，可能抛出 GraphStateException 异常
    public GraphServiceImpl(StateGraph stateGraph, ExecutorService executorService,
                            MultiTurnContextManager multiTurnContextManager) throws GraphStateException {
        // 1. 将 StateGraph 编译为 CompiledGraph（静态计算图），并配置“人工反馈节点前中断”
        this.compiledGraph = stateGraph.compile(
                CompileConfig.builder()
                        .interruptBefore(HUMAN_FEEDBACK_NODE) // 核心配置：执行到“人工反馈节点”前暂停计算图
                        .build()
        );
        // 2. 设置计算图最大迭代次数（防止无限循环）
        this.compiledGraph.setMaxIterations(100);
        // 3. 初始化线程池（用于计算图异步执行）
        this.executor = executorService;
        // 4. 初始化多轮上下文管理器（关联 threadId 上下文、对话历史）
        this.multiTurnContextManager = multiTurnContextManager;
    }

    /**
     * 将自然语言查询转换为SQL语句
     *
     * @param naturalQuery 自然语言查询语句
     * @param agentId 代理ID，用于标识处理请求的代理
     * @return 转换后的SQL语句字符串
     * @throws GraphRunnerException 当图执行器运行异常时抛出
     */
    @Override
    public String nl2sql(String naturalQuery, String agentId) throws GraphRunnerException {
        // 1. 调用编译后的 CompiledGraph 执行 NL2SQL 流程
        OverAllState state = compiledGraph
                // 传入执行参数：IS_ONLY_NL2SQL=true（仅执行NL2SQL，跳过人工审核等节点）、自然语言查询、代理ID
                .call(Map.of(IS_ONLY_NL2SQL, true, INPUT_KEY, naturalQuery, AGENT_ID, agentId),
                        // 构建执行配置（此处用默认配置，可扩展 threadId、超时时间等）
                        RunnableConfig.builder().build())
                // 若返回空（执行失败/无结果），抛出 GraphRunnerException 异常
                .orElseThrow();

        // 2. 从 OverAllState 中提取 SQL 生成结果（key=SQL_GENERATE_OUTPUT，默认值=""）
        return state.value(SQL_GENERATE_OUTPUT, "");
    }

    /**
     * 处理图数据流请求，根据请求类型执行相应的处理逻辑
     *
     * @param sink         用于发送服务器事件的响应式流接收器，用于向客户端推送图节点响应数据
     * @param graphRequest 图数据请求对象，包含线程ID、人工反馈内容等请求参数
     *                     客户端发起SSE请求 → 服务端校验threadId（无则生成UUID）→
     * 绑定threadId到StreamContext（上下文存储sink等资源）→
     * 判断是否有人工反馈 →
     *   ├─ 有反馈：执行“反馈修正流程”，通过sink推送修正结果；
     *   └─ 无反馈：执行“全新查询流程”，通过sink流式推送图节点结果；
     */
    @Override
    public void graphStreamProcess(Sinks.Many<ServerSentEvent<GraphNodeResponse>> sink, GraphRequest graphRequest) {
        // 1. 校验并初始化threadId
        if (!StringUtils.hasText(graphRequest.getThreadId())) {
            graphRequest.setThreadId(UUID.randomUUID().toString());
        }
        // 2. 提取threadId变量
        String threadId = graphRequest.getThreadId();
        // 3. 创建/获取与threadId绑定的流处理上下文，从map中获取线程实例，如果没有则创建流处理上下文
        StreamContext context = streamContextMap.computeIfAbsent(threadId, k -> new StreamContext());
        // 4. 将SSE发射器绑定到上下文
        context.setSink(sink);
        // 5. 根据是否有人工反馈，分支处理业务逻辑
//        如果字符串为 null，返回 false
//        如果字符串为空字符串 ("")，返回 false
//        如果字符串仅包含空白字符（空格、制表符等），返回 false
//        如果字符串包含至少一个非空白字符，返回 true
        if (StringUtils.hasText(graphRequest.getHumanFeedbackContent())) {
            handleHumanFeedback(graphRequest);
        } else {
            handleNewProcess(graphRequest);
        }
    }


    /**
     * 停止指定 threadId 的流式处理 线程安全：使用 remove 操作确保只有一个线程能获取到 context
     *
     * @param threadId 线程ID
     */
    @Override
    public void stopStreamProcessing(String threadId) {
        if (!StringUtils.hasText(threadId)) {
            return;
        }
        log.info("Stopping stream processing for threadId: {}", threadId);
        multiTurnContextManager.discardPending(threadId);
        StreamContext context = streamContextMap.remove(threadId);
        if (context != null) {
            context.cleanup();
            log.info("Cleaned up stream context for threadId: {}", threadId);
        }
    }

    /**
     * 处理新的流程请求，启动图执行流并订阅结果
     * @param graphRequest 图请求对象，包含查询参数、代理ID、线程ID等信息
     */
    private void handleNewProcess(GraphRequest graphRequest) {
        String query = graphRequest.getQuery();
        String agentId = graphRequest.getAgentId();
        String threadId = graphRequest.getThreadId();
        boolean nl2sqlOnly = graphRequest.isNl2sqlOnly();
        boolean humanReviewEnabled = graphRequest.isHumanFeedback() & !(nl2sqlOnly);

        // 参数校验：确保threadId、agentId和query都不能为空
        if (!StringUtils.hasText(threadId) || !StringUtils.hasText(agentId) || !StringUtils.hasText(query)) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        StreamContext context = streamContextMap.get(threadId);

        // 校验StreamContext是否存在且有效
        if (context == null || context.getSink() == null) {
            throw new IllegalStateException("StreamContext not found for threadId: " + threadId);
        }

        // 检查是否已经清理，如果已清理则不再启动新的流
        if (context.isCleaned()) {
            log.warn("StreamContext already cleaned for threadId: {}, skipping stream start", threadId);
            return;
        }

        // 构建多轮对话上下文并开始新一轮对话
        String multiTurnContext = multiTurnContextManager.buildContext(threadId);
        multiTurnContextManager.beginTurn(threadId, query);

        // 创建图执行流，传入必要的参数配置
        Flux<NodeOutput> nodeOutputFlux = compiledGraph.fluxStream(Map.of(IS_ONLY_NL2SQL, nl2sqlOnly, INPUT_KEY, query,
                AGENT_ID, agentId, HUMAN_REVIEW_ENABLED, humanReviewEnabled, PLAIN_REPORT, graphRequest.isPlainReport(),
                MULTI_TURN_CONTEXT, multiTurnContext), RunnableConfig.builder().threadId(threadId).build());

        // 订阅流结果并处理
        subscribeToFlux(context, nodeOutputFlux, graphRequest, agentId, threadId);
    }


    /**
     * 处理人类反馈请求，根据反馈内容恢复或重启对话流程
     *
     * @param graphRequest 包含代理ID、线程ID和人类反馈内容的图请求对象
     */
    private void handleHumanFeedback(GraphRequest graphRequest) {
        // 提取请求中的关键信息
        String agentId = graphRequest.getAgentId();
        String threadId = graphRequest.getThreadId();
        String feedbackContent = graphRequest.getHumanFeedbackContent();

        // 验证必要参数是否有效
        if (!StringUtils.hasText(threadId) || !StringUtils.hasText(agentId) || !StringUtils.hasText(feedbackContent)) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        // 获取与线程关联的流上下文
        StreamContext context = streamContextMap.get(threadId);
        if (context == null || context.getSink() == null) {
            throw new IllegalStateException("StreamContext not found for threadId: " + threadId);
        }

        // 如果上下文已被清理，则跳过处理
        if (context.isCleaned()) {
            log.warn("StreamContext already cleaned for threadId: {}, skipping stream start", threadId);
            return;
        }

        // 构造人类反馈数据结构
        Map<String, Object> feedbackData = Map.of("feedback", !graphRequest.isRejectedPlan(), "feedback_content",
                feedbackContent);
        OverAllState.HumanFeedback humanFeedback = new OverAllState.HumanFeedback(feedbackData, HUMAN_FEEDBACK_NODE);

        // 获取当前状态快照并准备恢复状态
        StateSnapshot stateSnapshot = compiledGraph.getState(RunnableConfig.builder().threadId(threadId).build());
        OverAllState resumeState = stateSnapshot.state();
        resumeState.withResume();
        resumeState.withHumanFeedback(humanFeedback);

        // 如果计划被拒绝，则重启上一轮对话
        if (graphRequest.isRejectedPlan()) {
            multiTurnContextManager.restartLastTurn(threadId);
        }

        // 更新多轮对话上下文状态
        resumeState.updateState(Map.of(MULTI_TURN_CONTEXT, multiTurnContextManager.buildContext(threadId)));

        // 从初始节点开始流式执行图流程
        Flux<NodeOutput> nodeOutputFlux = compiledGraph.fluxStreamFromInitialNode(resumeState,
                RunnableConfig.builder().threadId(threadId).build());
        subscribeToFlux(context, nodeOutputFlux, graphRequest, agentId, threadId);
    }


    /**
     * 订阅 Flux 并原子性地设置 Disposable 线程安全：使用 synchronized 确保 Disposable 设置的原子性
     * @param context        流式处理上下文
     * @param nodeOutputFlux 节点输出流
     * @param graphRequest   图请求
     * @param agentId        代理ID
     * @param threadId       线程ID
     */
    private void subscribeToFlux(StreamContext context, Flux<NodeOutput> nodeOutputFlux, GraphRequest graphRequest,
                                 String agentId, String threadId) {
        CompletableFuture.runAsync(() -> {
            // 在订阅之前检查上下文是否仍然有效
            if (context.isCleaned()) {
                log.debug("StreamContext cleaned before subscription for threadId: {}", threadId);
                return;
            }
            //Disposable 是 “订阅生命周期管控器” —— 核心作用是 “控制 Flux/Mono 订阅的启停、释放资源、取消异步流执行”。
            Disposable disposable = nodeOutputFlux.subscribe(output -> handleNodeOutput(graphRequest, output),
                    error -> handleStreamError(agentId, threadId, error),
                    () -> handleStreamComplete(agentId, threadId));
            // 原子性地设置 Disposable，如果已经清理则立即释放
            synchronized (context) {
                if (context.isCleaned()) {
                    // 如果已经清理，立即释放刚创建的 Disposable
                    if (disposable != null && !disposable.isDisposed()) {
                        disposable.dispose();
                    }
                } else {
                    // 只有在未清理的情况下才设置 Disposable
                    context.setDisposable(disposable);
                }
            }
        }, executor);
    }

    /**
     * 处理流式错误 线程安全：使用 remove 操作确保只有一个线程能获取到 context
     */
    private void handleStreamError(String agentId, String threadId, Throwable error) {
        log.error("Error in stream processing for threadId: {}: ", threadId, error);
        StreamContext context = streamContextMap.remove(threadId);
        if (context != null && !context.isCleaned() && context.getSink() != null) {
            // 检查 sink 是否还有订阅者
            if (context.getSink().currentSubscriberCount() > 0) {
                context.getSink()
                        .tryEmitNext(ServerSentEvent
                                .builder(GraphNodeResponse.error(agentId, threadId,
                                        "Error in stream processing: " + error.getMessage()))
                                .event(STREAM_EVENT_ERROR)
                                .build());
                context.getSink().tryEmitComplete();
            }
            // 清理资源（cleanup 内部已经保证只执行一次）
            context.cleanup();
        }
    }

    /**
     * 处理流式完成 线程安全：使用 remove 操作确保只有一个线程能获取到 context
     */
    private void handleStreamComplete(String agentId, String threadId) {
        log.info("Stream processing completed successfully for threadId: {}", threadId);
        multiTurnContextManager.finishTurn(threadId);
        StreamContext context = streamContextMap.remove(threadId);
        if (context != null && !context.isCleaned() && context.getSink() != null) {
            if (context.getSink().currentSubscriberCount() > 0) {
                context.getSink()
                        .tryEmitNext(ServerSentEvent.builder(GraphNodeResponse.complete(agentId, threadId))
                                .event(STREAM_EVENT_COMPLETE)
                                .build());
                context.getSink().tryEmitComplete();
            }
            context.cleanup();
        }
    }

    /**
     * 处理节点输出
     */
    private void handleNodeOutput(GraphRequest request, NodeOutput output) {
        log.debug("Received output: {}", output.getClass().getSimpleName());
        if (output instanceof StreamingOutput streamingOutput) {  //判断output类型 是否是StreamingOutput类型，如果是则自动强转为streamingOutput
            handleStreamNodeOutput(request, streamingOutput);
        }
    }

    /**
     * 执行流式节点输出
     * @param request
     * @param output
     */
    private void handleStreamNodeOutput(GraphRequest request, StreamingOutput output) {
        String threadId = request.getThreadId();
        StreamContext context = streamContextMap.get(threadId);
        // 检查是否已经停止处理（上下文为空/无SSE发射器 → 直接返回）
        if (context == null || context.getSink() == null) {
            log.debug("Stream processing already stopped for threadId: {}, skipping output", threadId);
            return;
        }
        String node = output.node(); // 图节点名称（如PlannerNode）
        String chunk = output.chunk(); // 节点输出的文本片段（如SQL片段、自然语言结果）
        log.debug("Received Stream output: {}", chunk); //

        if (chunk == null || chunk.isEmpty()) {
            return;
        }

        // 如果是文本标记符号，则更新文本类型
        TextType originType = context.getTextType();
        TextType textType;
        boolean isTypeSign = false;
        if (originType == null) {
            textType = TextType.getTypeByStratSign(chunk);
            if (textType != TextType.TEXT) {
                isTypeSign = true;
            }
            context.setTextType(textType);
        } else {
            textType = TextType.getType(originType, chunk);
            if (textType != originType) {
                isTypeSign = true;
            }
            context.setTextType(textType);
        }
        // 文本标记符号不返回给前端
        if (!isTypeSign) {
            if (PlannerNode.class.getSimpleName().equals(node)) {
                multiTurnContextManager.appendPlannerChunk(threadId, chunk);
            }
            // 封装业务响应对象（GraphNodeResponse）→ 最终推送给前端的数据结构
            GraphNodeResponse response = GraphNodeResponse.builder()
                    .agentId(request.getAgentId()) // 代理ID（区分不同业务线）
                    .threadId(threadId) // 流程唯一标识（用于上下文关联）
                    .nodeName(node) // 输出该片段的图节点名称
                    .text(chunk) // 核心业务文本（如SQL片段、自然语言结果）
                    .textType(textType) // 文本类型（SQL/JSON/TEXT）
                    .build();
            // 检查发送是否成功，如果失败说明客户端已断开
            Sinks.EmitResult result = context.getSink().tryEmitNext(ServerSentEvent.builder(response).build());
            if (result.isFailure()) {
                log.warn("Failed to emit data to sink for threadId: {}, result: {}. Stopping stream processing.",
                        threadId, result);
                // 如果发送失败，停止处理
                stopStreamProcessing(threadId);
            }
        }
    }

}
