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

package com.alibaba.cloud.ai.dataagent.mapper;

import com.alibaba.cloud.ai.dataagent.entity.Agent;
import com.alibaba.cloud.ai.dataagent.entity.UserAgentRel;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AgentMapper {

	@Select("""
			SELECT DISTINCT agt.* FROM agent agt INNER join user_agent_rel uar 
			ON uar.agent_id = agt.id  
			  AND uar.user_id = #{userId}  -- user_id为字符串类型，加引号
			  AND uar.deleted = 0    -- 过滤已删除的关联记录 
			ORDER BY agt.create_time DESC
			""")
	List<Agent> findByIdAll(String userId);

	@Select("""
			SELECT * FROM agent ORDER BY create_time DESC;
			""")
	List<Agent> findAll();

	@Select("""
			SELECT * FROM agent WHERE id = #{id}
			""")
	Agent findById(Long id);

	@Select("""
			SELECT DISTINCT agt.* FROM agent agt INNER join user_agent_rel uar 
			ON uar.agent_id = agt.id  
			  AND uar.user_id = #{userId}  -- user_id为字符串类型，加引号
			  AND uar.deleted = 0    -- 过滤已删除的关联记录
		    WHERE status = #{status} 
			  ORDER BY agt.create_time DESC
			""")
	List<Agent> findByStatus(String status, Long userId);
	@Select("""
			SELECT DISTINCT agt.* FROM agent agt
		    WHERE status = #{status} 
			  ORDER BY agt.create_time DESC
			""")
	List<Agent> findByStatus(String status);

	@Select("""
                    SELECT  DISTINCT agt.* FROM agent agt INNER join user_agent_rel uar 
                    ON uar.agent_id = agt.id
            AND uar.user_id = #{userId}  -- user_id为字符串类型，加引号
            AND uar.deleted = 0    -- 过滤已删除的关联记录
                    WHERE (agt.name LIKE CONCAT('%', #{keyword}, '%')
                    	   OR agt.description LIKE CONCAT('%', #{keyword}, '%')
                    	   OR agt.tags LIKE CONCAT('%', #{keyword}, '%'))
                    ORDER BY agt.create_time DESC
                    """)
	List<Agent> searchByKeyword(@Param("keyword") String keyword,@Param("userId") Long userId);
	@Select("""
                    SELECT  DISTINCT agt.* FROM agent agt
                    WHERE (agt.name LIKE CONCAT('%', #{keyword}, '%')
                    	   OR agt.description LIKE CONCAT('%', #{keyword}, '%')
                    	   OR agt.tags LIKE CONCAT('%', #{keyword}, '%'))
                    ORDER BY agt.create_time DESC
                    """)
	List<Agent> searchByKeyword(@Param("keyword") String keyword);

	@Select("""
			<script>
				SELECT * FROM agent
				<where>
					<if test='status != null and status != ""'>
						AND status = #{status}
					</if>
					<if test='keyword != null and keyword != ""'>
						AND (name LIKE CONCAT('%', #{keyword}, '%')
							 OR description LIKE CONCAT('%', #{keyword}, '%')
							 OR tags LIKE CONCAT('%', #{keyword}, '%'))
					</if>
				</where>
				ORDER BY create_time DESC
			</script>
			""")
	List<Agent> findByConditions(@Param("status") String status, @Param("keyword") String keyword);

	@Insert("""
			INSERT INTO agent (name, description, avatar, status, api_key, api_key_enabled, prompt, category, admin_id, tags, create_time, update_time, human_review_enabled)
			VALUES (#{name}, #{description}, #{avatar}, #{status}, #{apiKey}, #{apiKeyEnabled}, #{prompt}, #{category}, #{adminId}, #{tags}, #{createTime}, #{updateTime}, #{humanReviewEnabled})
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
	int insert(Agent agent);
	@Insert("""
			INSERT INTO user_agent_rel (user_id, agent_id, is_default, create_time, deleted)
			VALUES (#{userId}, #{agentId}, #{isDefault}, #{createTime}, #{deleted})
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
	int inUserAgent(UserAgentRel userAgentRel);

	@Update("""
			<script>
			          UPDATE agent
			          <trim prefix="SET" suffixOverrides=",">
			            <if test='name != null'>name = #{name},</if>
			            <if test='description != null'>description = #{description},</if>
			            <if test='avatar != null'>avatar = #{avatar},</if>
			            <if test='status != null'>status = #{status},</if>
			            <if test='apiKey != null'>api_key = #{apiKey},</if>
			            <if test='apiKeyEnabled != null'>api_key_enabled = #{apiKeyEnabled},</if>
			            <if test='prompt != null'>prompt = #{prompt},</if>
			            <if test='category != null'>category = #{category},</if>
			            <if test='adminId != null'>admin_id = #{adminId},</if>
			            <if test='tags != null'>tags = #{tags},</if>
			            <if test='humanReviewEnabled != null'>human_review_enabled = #{humanReviewEnabled},</if>
			            update_time = NOW()
			          </trim>
			          WHERE id = #{id}
			</script>
			""")
	int updateById(Agent agent);

	@Update("""
			UPDATE agent
			SET api_key = #{apiKey}, api_key_enabled = #{apiKeyEnabled}, update_time = NOW()
			WHERE id = #{id}
			""")
	int updateApiKey(@Param("id") Long id, @Param("apiKey") String apiKey,
			@Param("apiKeyEnabled") Integer apiKeyEnabled);

	@Update("""
			UPDATE agent
			SET api_key_enabled = #{enabled}, update_time = NOW()
			WHERE id = #{id}
			""")
	int toggleApiKey(@Param("id") Long id, @Param("enabled") Integer enabled);

	@Delete("""
			DELETE FROM agent WHERE id = #{id}
			""")
	int deleteById(Long id);
	@Delete("""
			DELETE FROM user_agent_rel WHERE agent_id = #{agentId} AND	user_id =#{userId}
			""")
	int deleteByUserAgent(Long agentId, String userId);


}
