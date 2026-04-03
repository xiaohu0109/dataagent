package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.Utils.RsaUtils;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.service.UserService;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Log4j2
@RequestMapping("/api/user")
@RestController
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     * 支持按用户名模糊查询
     */
    @GetMapping("/list")
    public AjaxResult getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {
        log.info("参数{}+{}+{}", username, pageNum, pageSize);
        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> userPage = userService.getUserPage(page, username);
        return AjaxResult.success("查询成功", userPage);
    }
    /**
     * 查询用户角色权限
     */
    @GetMapping("/{id}/roles")
    public AjaxResult getUserRoles(@PathVariable Long id) {
        return AjaxResult.success("查询成功", userService.getUserRoles(id));
    }

    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/{id}")
    public AjaxResult getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        user.setAgentIds(userService.getUserAgent(id));
        user.setRoleIds(userService.getUserRolesId(id));
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        return AjaxResult.success("查询成功", user);
    }

    /**
     * 创建新用户
     */
    @PostMapping
    public AjaxResult createUser(@RequestBody User user) {
        return userService.CreateUser(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update/id")
    public AjaxResult updateUser(@RequestBody User user) {

        return  userService.updateUser(user);
    }

    /**
     * 删除单个用户
     */
    @DeleteMapping("/{id}")
    public AjaxResult deleteUser(@PathVariable Long id) {
        boolean result = userService.deleteById(id);
        if (result) {
            return AjaxResult.success("用户删除成功");
        } else {
            return AjaxResult.error("用户删除失败");
        }
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public AjaxResult batchDeleteUsers(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return AjaxResult.error("请选择要删除的用户");
        }
        int count = userService.batchDelete(ids);
        return AjaxResult.success("成功删除" + count + "个用户");
    }

    /**
     * 修改用户状态
     */
    @PatchMapping("/{id}/status")
    public AjaxResult updateUserStatus(@PathVariable Long id) {
        int result = userService.updateUserStatus(id);
        if (result > 0) {
            return AjaxResult.success("用户状态更新成功");
        } else {
            return AjaxResult.error("用户状态更新失败");
        }
    }

    /**
     * 统计用户总量
     */
    @GetMapping("/count")
    public AjaxResult countUsers() {
        long count = userService.Usercount();
        return AjaxResult.success(count);
    }




}
