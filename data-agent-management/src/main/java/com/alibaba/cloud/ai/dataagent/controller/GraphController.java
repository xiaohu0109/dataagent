/*
 * Copyright 2024-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.dto.GraphRequest;
import com.alibaba.cloud.ai.dataagent.service.graph.GraphService;
import com.alibaba.cloud.ai.dataagent.vo.GraphNodeResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import static com.alibaba.cloud.ai.dataagent.common.constant.Constant.STREAM_EVENT_COMPLETE;
import static com.alibaba.cloud.ai.dataagent.common.constant.Constant.STREAM_EVENT_ERROR;

/**
 * @author zhangshenghang
 * @author vlsmb
 */
@Slf4j // 日志注解
@RestController // 标识为REST控制器（WebFlux环境下适配响应式返回值）
@AllArgsConstructor // Lombok：全参构造器，注入GraphService
@CrossOrigin(origins = "*") // 跨域允许所有源（生产环境需限制）
@RequestMapping("/api") // 基础路径
public class GraphController {

	private final GraphService graphService;

	/**
	 * 流式搜索接口，用于处理基于 Server-Sent Events (SSE) 的实时数据流响应。
	 * 客户端通过该接口发起一个搜索请求，并持续接收服务端推送的图节点响应数据。
	 * 这段代码是Spring WebFlux + SSE（Server-Sent Events） 实现的异步流式接口，
	 * 核心作用是为客户端提供 “图节点数据” 的实时流式推送能力，
	 * 适用于 AI 数据代理（DataAgent）场景下的异步搜索 / 处理结果实时返回。
	 * required 表示参数可选可以不填
	 * @param agentId 当前代理 ID，标识执行操作的智能体
	 * @param threadId 可选线程 ID，用于追踪对话或任务上下文
	 * @param query 搜索查询语句
	 * @param humanFeedback 是否包含人工反馈信息
	 * @param humanFeedbackContent 人工反馈的具体内容（可选）
	 * @param rejectedPlan 是否拒绝了某个计划
	 * @param nl2sqlOnly 是否仅执行自然语言到 SQL 的转换流程
	 * @param plainReport 是否以纯文本格式输出报告
	 * @param response HTTP 响应对象，用于设置 SSE 相关头部信息
	 * @return 返回一个 Server-Sent Event 数据流，其中包含 GraphNodeResponse 类型的数据
	 */
	@GetMapping(value = "/stream/search", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<ServerSentEvent<GraphNodeResponse>> streamSearch(@RequestParam("agentId") String agentId,
			@RequestParam(value = "threadId", required = false) String threadId, @RequestParam("query") String query,
			@RequestParam(value = "humanFeedback", required = false) boolean humanFeedback,
			@RequestParam(value = "humanFeedbackContent", required = false) String humanFeedbackContent,
			@RequestParam(value = "rejectedPlan", required = false) boolean rejectedPlan,
			@RequestParam(value = "nl2sqlOnly", required = false) boolean nl2sqlOnly,
			@RequestParam(value = "plainReport", required = false) boolean plainReport, HttpServletResponse response) {
		// 设置 SSE 所需的 HTTP 头部信息，确保浏览器正确解析事件流
		response.setCharacterEncoding("UTF-8");
		response.setContentType("text/event-stream");
		response.setHeader("Cache-Control", "no-cache");
		response.setHeader("Connection", "keep-alive");
		response.setHeader("Access-Control-Allow-Origin", "*");
		response.setHeader("Access-Control-Allow-Headers", "Cache-Control");

		// 创建 Sink 用于向客户端发送事件流数据 代替SseEmitter
//		Sinks.Many：Reactor 的 “多播发射器”，用于向多个订阅者发送事件（这里unicast表示单订阅者，适配单个客户端连接）；
//		onBackpressureBuffer()：背压策略 —— 当客户端消费速度慢于服务端生产速度时，缓存数据（避免数据丢失）；
//		作用：graphService处理数据时，通过sink向客户端推送ServerSentEvent事件。
		Sinks.Many<ServerSentEvent<GraphNodeResponse>> sink = Sinks.many().unicast().onBackpressureBuffer();

		// 构建 GraphRequest 请求对象，封装所有传入参数
		GraphRequest request = GraphRequest.builder()
			.agentId(agentId)
			.threadId(threadId)
			.query(query)
			.humanFeedback(humanFeedback)
			.humanFeedbackContent(humanFeedbackContent)
			.rejectedPlan(rejectedPlan)
			.nl2sqlOnly(nl2sqlOnly)
			.plainReport(plainReport)
			.build();

		// 调用 graphService 开始异步处理并推送结果至 sink
		graphService.graphStreamProcess(sink, request);

		// 对输出流进行过滤与生命周期监听处理
		return sink.asFlux()
				// 过滤无效事件：仅保留complete/error事件，或data非空的业务事件
				.filter(sse -> {
					if (STREAM_EVENT_COMPLETE.equals(sse.event()) || STREAM_EVENT_ERROR.equals(sse.event())) {
						return true; // 完成/错误事件必须推送，告知客户端流程状态
					}
					return sse.data() != null && sse.data().getText() != null && !sse.data().getText().isEmpty(); // 过滤空数据
				})
				// 生命周期监听：订阅/取消/错误/完成时的处理
				.doOnSubscribe(subscription -> log.info("客户端订阅，threadId: {}", request.getThreadId()))
				.doOnCancel(() -> { // 客户端断开连接（如关闭页面）
					log.info("客户端断开连接，threadId: {}", request.getThreadId());
					graphService.stopStreamProcessing(request.getThreadId()); // 终止图计算，释放Disposable
				})
				.doOnError(e -> { // 流异常
					log.error("流式处理异常，threadId: {}", request.getThreadId(), e);
					graphService.stopStreamProcessing(request.getThreadId()); // 终止流程，避免资源泄露
				})
				.doOnComplete(() -> log.info("流推送完成，threadId: {}", request.getThreadId()));
	}


}
