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
package com.alibaba.cloud.ai.dataagent.service.agent;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dataagent.Utils.RsaUtils;
import com.alibaba.cloud.ai.dataagent.entity.Agent;
import com.alibaba.cloud.ai.dataagent.entity.UserAgentRel;
import com.alibaba.cloud.ai.dataagent.mapper.AgentMapper;
import com.alibaba.cloud.ai.dataagent.service.UserService;
import com.alibaba.cloud.ai.dataagent.service.file.FileStorageService;
import com.alibaba.cloud.ai.dataagent.service.vectorstore.AgentVectorStoreService;
import com.alibaba.cloud.ai.dataagent.util.ApiKeyUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

/**
 * Agent Service Class
 */
@Slf4j
@Service
@AllArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final AgentMapper agentMapper;

    private final AgentVectorStoreService agentVectorStoreService;

    private final FileStorageService fileStorageService;
    private final UserService userService;

    @Override
    public List<Agent> findAll() {
        String loginIds = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIds);
        log.info("用户searchID{}查询智能体", loginIds);
        //检查用户状态
        if (userService.selectStatus(loginId) == 0){
            return null;
        }
        //超级管理员查询全部智能体
        if (loginIds.equals("1")) {
            List<Agent> all = agentMapper.findAll();
            return all;
        }
        return agentMapper.findByIdAll(loginIds);
    }

    @Override
    public Agent findById(Long id) {
        String loginIds = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIds);
        //检查用户状态
        if (userService.selectStatus(loginId) == 0){
            return null;
        }
        return agentMapper.findById(id);
    }

    @Override
    public List<Agent> findByStatus(String status) {
        String loginIds = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIds);
        log.info("用户searchID{}", loginId);
        //检查用户状态
        if (userService.selectStatus(loginId) == 0){
            return null;
        }
       //超级管理员查询全部智能体
        if (loginId == 1) {
            return agentMapper.findByStatus(status);
        }
        return agentMapper.findByStatus(status, loginId);
    }

    @Override
    public List<Agent> search(String keyword) {
        Long loginId = (Long) StpUtil.getSession().getLoginId();
        log.info("用户searchID{}", loginId);
        //检查用户状态
        if (userService.selectStatus(loginId) == 0){
            return null;
        }
        //超级管理员查询全部智能体
        if (loginId == 1) {
            return agentMapper.searchByKeyword(keyword);
        }
        return agentMapper.searchByKeyword(keyword, loginId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Agent save(Agent agent) {
        LocalDateTime now = LocalDateTime.now();

        if (agent.getId() == null) {
            // Add
            agent.setCreateTime(now);
            agent.setUpdateTime(now);
            // 确保 humanReviewEnabled 不为 null
            if (agent.getHumanReviewEnabled() == null) {
                agent.setHumanReviewEnabled(0);
            }
            if (agent.getApiKeyEnabled() == null) {
                agent.setApiKeyEnabled(0);
            }
            log.info("Adding new agentId: {}", agent.getId());
            log.info("UserId: {}", StpUtil.getSession().getLoginId());
            agentMapper.insert(agent);
            // 添加用户和代理关系
            UserAgentRel userAgentRel = new UserAgentRel();
            userAgentRel.setUserId(StpUtil.getSession().getLoginId().toString());
            userAgentRel.setAgentId(agent.getId().toString());
            userAgentRel.setDeleted(0);
            userAgentRel.setIsDefault(0);
            userAgentRel.setSort(0);
            userAgentRel.setCreateTime(now);
            agentMapper.inUserAgent(userAgentRel);
        } else {
            // Update
            agent.setUpdateTime(now);
            // 确保 humanReviewEnabled 不为 null
            if (agent.getHumanReviewEnabled() == null) {
                agent.setHumanReviewEnabled(0);
            }
            if (agent.getApiKeyEnabled() == null) {
                agent.setApiKeyEnabled(0);
            }
            // 更新API Key
            agentMapper.updateById(agent);
        }

        return agent;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteById(Long id) {
        try {
            // 获取头像信息用于文件清理
            Agent existing = agentMapper.findById(id);
            String avatar = existing != null ? existing.getAvatar() : null;

            // Delete agent record from database
            agentMapper.deleteById(id);
            //删除用户管理信息的关系
            agentMapper.deleteByUserAgent(id, StpUtil.getSession().getLoginId().toString());

            // Also clean up the agent's vector data
            if (agentVectorStoreService != null) {
                try {
                    agentVectorStoreService.deleteDocumentsByMetedata(id.toString(), new HashMap<>());
                    log.info("Successfully deleted vector data for agent: {}", id);
                } catch (Exception vectorException) {
                    log.warn("Failed to delete vector data for agent: {}, error: {}", id, vectorException.getMessage());
                    // Vector data deletion failure does not affect the main process
                }
            }

            // 清理头像文件
            try {
                if (avatar != null && !avatar.isBlank()) {
                    fileStorageService.deleteFile(avatar);
                    log.info("Successfully deleted avatar file: {} for agent: {}", avatar, id);
                }
            } catch (Exception avatarEx) {
                log.warn("Failed to cleanup avatar file: {} for agent: {}, error: {}", avatar, id,
                        avatarEx.getMessage());
            }

            log.info("Successfully deleted agent: {}", id);
        } catch (Exception e) {
            log.error("Failed to delete agent: {}", id, e);
            throw e;
        }
    }

    @Override
    public Agent generateApiKey(Long id) {
        Agent agent = requireAgent(id);
        String apiKey = ApiKeyUtil.generate();
        agentMapper.updateApiKey(id, apiKey, 1);
        agent.setApiKey(apiKey);
        agent.setApiKeyEnabled(1);
        return agent;
    }

    @Override
    public Agent resetApiKey(Long id) {
        return generateApiKey(id);
    }

    @Override
    public Agent deleteApiKey(Long id) {
        Agent agent = requireAgent(id);
        agentMapper.updateApiKey(id, null, 0);
        agent.setApiKey(null);
        agent.setApiKeyEnabled(0);
        return agent;
    }

    @Override
    public Agent toggleApiKey(Long id, boolean enabled) {
        agentMapper.toggleApiKey(id, enabled ? 1 : 0);
        Agent agent = requireAgent(id);
        agent.setApiKeyEnabled(enabled ? 1 : 0);
        return agent;
    }

    @Override
    public String getApiKeyMasked(Long id) {
        Agent agent = requireAgent(id);
        String apiKey = agent.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return null;
        }
        return ApiKeyUtil.mask(apiKey);
    }

    private Agent requireAgent(Long id) {
        Agent agent = agentMapper.findById(id);
        if (agent == null) {
            throw new IllegalArgumentException("Agent not found: " + id);
        }
        return agent;
    }

    @Override
    public List<Agent> pgfindAll() {
        return agentMapper.findAll();
    }
}
