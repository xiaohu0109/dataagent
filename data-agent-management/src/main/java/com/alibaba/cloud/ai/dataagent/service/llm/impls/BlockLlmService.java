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

package com.alibaba.cloud.ai.dataagent.service.llm.impls;

import com.alibaba.cloud.ai.dataagent.service.aimodelconfig.AiModelRegistry;
import com.alibaba.cloud.ai.dataagent.service.llm.LlmService;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class BlockLlmService implements LlmService {

	private final AiModelRegistry registry;
	/**
	 * 调用聊天客户端发送系统消息和用户消息
	 * @param system 系统消息内容
	 * @param user 用户消息内容
	 * @return 返回聊天响应的Flux流
	 */
	@Override
	public Flux<ChatResponse> call(String system, String user) {
		//本次请求为一次性请求，使用Mono.fromCallable解决阻塞线程的问题，将线程交给线程池进行管理，分配非核心线程进行操作
		return Mono
			.fromCallable(() -> registry.getChatClient().prompt().system(system).user(user).call().chatResponse())
			.flux();
	}

	/**
	 * 调用聊天客户端仅发送系统消息
	 * @param system 系统消息内容
	 * @return 返回聊天响应的Flux流
	 */
	@Override
	public Flux<ChatResponse> callSystem(String system) {
		return Mono.fromCallable(() -> registry.getChatClient().prompt().system(system).call().chatResponse()).flux();
	}

	/**
	 * 调用聊天客户端仅发送用户消息
	 * @param user 用户消息内容
	 * @return 返回聊天响应的Flux流
	 */
	@Override
	public Flux<ChatResponse> callUser(String user) {
		return Mono.fromCallable(() -> registry.getChatClient().prompt().user(user).call().chatResponse()).flux();
	}


}
