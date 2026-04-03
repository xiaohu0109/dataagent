package com.alibaba.cloud.ai.dataagent.service;

import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface RoleService extends IService<Role> {

    /**
     * 分页查询角色列表
     * @param page 分页参数
     * @param roleName 角色名称（可选，用于模糊查询）
     * @return 分页结果
     */
    IPage<Role> getRolePage(Page<Role> page, String roleName);

    /**
     * 批量删除角色
     * @param ids 角色ID列表
     * @return 删除的数量
     */
    int batchDelete(List<Long> ids);

    /**
     * 更新角色状态（启用/禁用切换）
     * @param id 角色ID
     * @return 更新影响的行数
     */
    int updateRoleStatus(Long id);

    void insertRole(String roleId, String userID);

    Object selectListAll();
}
