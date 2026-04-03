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

package com.alibaba.cloud.ai.dataagent.service.llm;

import com.alibaba.cloud.ai.dataagent.common.util.ChatResponseUtil;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

public interface LlmService {

	Flux<ChatResponse> call(String system, String user);

	Flux<ChatResponse> callSystem(String system);

	Flux<ChatResponse> callUser(String user);

	@Deprecated // 表示被注解的元素已过时 block()作用是将Flux<ChatResponse> 转换为完整的字符串 会阻塞当前线程，违背 WebFlux 异步非阻塞的设计原则；
	default String blockToString(Flux<ChatResponse> responseFlux) {
		return toStringFlux(responseFlux).collect(StringBuilder::new, StringBuilder::append)
			.map(StringBuilder::toString)
			.block();
	}

	/**
	 * 流式响应转换  将 Flux<ChatResponse>（AI 原始响应）转换为 Flux<String>转换为纯文本流
	 * @param responseFlux
	 * @return
	 */
	default Flux<String> toStringFlux(Flux<ChatResponse> responseFlux) {
		return responseFlux.map(ChatResponseUtil::getText);
//		map 方法接收一个 Function<T, R> 类型的参数（这里是 ChatResponseUtil::getText 方法引用），规则是：
//		T：输入类型（此处为 ChatResponse，AI 原始响应对象）；
//		R：输出类型（此处为 String，提取后的纯文本）；
	}

}
