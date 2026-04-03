package com.alibaba.cloud.ai.dataagent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.annotation.Nullable;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @description 用户表
 * @author https://www.json.cn/
 * @date 2026-01-20
 */
@Data
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 用户ID（主键）
    */
    @TableId(type = IdType.AUTO)  // 默认策略
    private String id;

    /**
    * 用户名（唯一，用于登录/展示）
    */
    private String username;

    /**
    * 密码（建议加密存储，如MD5/SHA256）
    */
    private String password;

    /**
    * 手机号（唯一，用于验证/联系）
    */
    private String phone;

    /**
    * 邮箱（可选，用于登录/找回密码）
    */
    private String email;

    /**
    * 用户头像地址
    */
    private String avatar;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 更新时间
    */
    private LocalDateTime updateTime;

    /**
    * 状态：0-禁用，1-正常
    */
    private Integer status;

    private Integer deptId;

    /**
    * 权限列表
    */
    @TableField(exist = false)
    private List<String> permissions;
    /**
    * 角色列表
    */
    @TableField(exist = false)
    private List<String> roles;
    /**
    * 角色id
    */
    @TableField(exist = false)
    private List<Long> roleIds;

    @TableField(exist = false)
    private List<Long> agentIds;

}
