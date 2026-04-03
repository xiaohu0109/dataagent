package com.alibaba.cloud.ai.dataagent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @description 角色表
 * @author https://www.json.cn/
 * @date 2026-01-26
 */
@Data
@TableName("sys_role")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    /**
    * id
    */
    private Long id;

    /**
    * 角色名称
    */
    private String roleName;

    /**
    * 角色编码
    */
    private String roleCode;

    /**
    * 描述
    */
    private String description;

    /**
    * 数据范围（1:全部，2:本部门，3:自定义）
    */
    private Integer dataScope;

    /**
    * 状态（0:禁用，1:启用）
    */
    private Integer status;

    /**
    * create_time
    */
    private LocalDateTime createTime;

}
