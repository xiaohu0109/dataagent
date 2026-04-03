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

package com.alibaba.cloud.ai.dataagent.dto.planner;

import com.alibaba.cloud.ai.dataagent.common.constant.Constant;
import com.alibaba.cloud.ai.dataagent.common.util.JsonUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plan {

	@JsonProperty("thought_process")
	private String thoughtProcess;

	@JsonProperty("execution_plan")
	private List<ExecutionStep> executionPlan;

	@Override
	public String toString() {
		return "Plan{" + "thoughtProcess='" + thoughtProcess + '\'' + ", executionPlan=" + executionPlan + '}';
	}

	// 为NL2SQL模式准备的Plan，只走SQL生成
	private static final String NL2SQL_PLAN_JSON;

	static {
		// 1. 构建单个执行步骤：步骤1，调用SQL生成节点
		ExecutionStep step = new ExecutionStep();
		ExecutionStep.ToolParameters parameters = new ExecutionStep.ToolParameters();
		parameters.setInstruction("SQL生成"); // 步骤指令
		step.setStep(1); // 步骤编号
		step.setToolToUse(Constant.SQL_GENERATE_NODE); // 要调用的节点（来自之前的常量类）
		step.setToolParameters(parameters); // 步骤参数

		// 2. 构建Plan对象：设置思考过程+执行步骤列表
		Plan plan = new Plan();
		plan.setThoughtProcess("根据问题生成SQL");
		plan.setExecutionPlan(List.of(step)); // 执行计划只有1个步骤

		// 3. 将Plan序列化为格式化的JSON字符串
		try {
			NL2SQL_PLAN_JSON = JsonUtil.getObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(plan);
		} catch (JsonProcessingException e) {
			// 静态代码块不能抛检查异常，转为运行时异常（类加载失败）
			throw new RuntimeException(e);
		}
	}

	public static String nl2SqlPlan() {
		return NL2SQL_PLAN_JSON;
	}

}
