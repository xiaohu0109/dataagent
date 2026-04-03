package com.alibaba.cloud.ai.dataagent.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @description 用户-智能体关联表
 * @author https://www.json.cn/
 * @date 2026-01-23
 */
@Data
public class UserAgentRel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 主键ID
    */
    private Long id;

    /**
    * 用户ID
    */
    private String userId;

    /**
    * 智能体ID
    */
    private String agentId;

    /**
    * 是否用户默认智能体：0-否 1-是
    */
    private Integer isDefault;

    /**
    * 排序值
    */
    private Integer sort;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 更新时间
    */
    private LocalDateTime updateTime;

    /**
    * 逻辑删除：0-未删 1-已删
    */
    private Integer deleted;

}
