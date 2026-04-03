package com.alibaba.cloud.ai.dataagent.service;

import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface UserService extends IService<User> {

    /**
     * 分页查询用户
     * @param page 分页参数
     * @param username 用户名（模糊查询）
     * @return 用户分页数据
     */
    IPage<User> getUserPage(Page<User> page, String username);

    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 删除成功的记录数
     */
    int batchDelete(List<Long> ids);

    /**
     * 修改用户状态
     * @param id 用户ID
     * @return 更新成功的记录数
     */
    int updateUserStatus(Long id);

    List<Role> getUserRoles(Long id);

    int SaveUser(User user);

    AjaxResult updateUser(User user);

    AjaxResult CreateUser(User user);


    List<Long> getUserAgent(Long userId);

    List<Long> getUserRolesId(Long id);

    int selectStatus(Long loginId);

    boolean deleteById(Long id);

    long Usercount();
}
