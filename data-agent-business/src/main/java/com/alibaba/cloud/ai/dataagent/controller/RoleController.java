package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.alibaba.cloud.ai.dataagent.service.RoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Log4j2
@RequestMapping("/api/role")
@RestController
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 分页查询角色列表
     * 支持按角色名称模糊查询
     */
    @GetMapping("/list")
    public AjaxResult getRoleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {
        log.info("参数{}+{}+{}", roleName, pageNum, pageSize);
        Page<Role> page = new Page<>(pageNum, pageSize);
        return AjaxResult.success("查询成功", roleService.getRolePage(page, roleName));
    }

    /**
     * 根据ID获取用户角色详情
     */
    @GetMapping("/{id}")
    public AjaxResult getRoleById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return AjaxResult.error("角色不存在");
        }
        return AjaxResult.success("查询成功", role);
    }

    /**
     * 创建新角色
     */
    @PostMapping
    public AjaxResult createRole(@RequestBody Role role) {
        // 设置默认值
        if (role.getStatus() == null) {
            role.setStatus(1); // 默认启用状态
        }
        role.setCreateTime(LocalDateTime.now());

        boolean result = roleService.save(role);
        if (result) {
            return AjaxResult.success("角色创建成功", role);
        } else {
            return AjaxResult.error("角色创建失败");
        }
    }

    /**
     * 更新角色信息
     */
    @PutMapping
    public AjaxResult updateRole(@RequestBody Role role) {
        Role existingRole = roleService.getById(role.getId());
        if (existingRole == null) {
            return AjaxResult.error("角色不存在");
        }

        role.setCreateTime(existingRole.getCreateTime()); // 保持创建时间不变
        boolean result = roleService.updateById(role);
        if (result) {
            return AjaxResult.success("角色更新成功", role);
        } else {
            return AjaxResult.error("角色更新失败");
        }
    }

    /**
     * 删除单个角色
     */
    @DeleteMapping("/{id}")
    public AjaxResult deleteRole(@PathVariable Long id) {
        boolean result = roleService.removeById(id);
        if (result) {
            return AjaxResult.success("角色删除成功");
        } else {
            return AjaxResult.error("角色删除失败");
        }
    }

    /**
     * 批量删除角色
     */
    @DeleteMapping("/batch")
    public AjaxResult batchDeleteRoles(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return AjaxResult.error("请选择要删除的角色");
        }
        int count = roleService.batchDelete(ids);
        return AjaxResult.success("成功删除" + count + "个角色");
    }

    /**
     * 修改角色状态
     */
    @PatchMapping("/{id}/status")
    public AjaxResult updateRoleStatus(@PathVariable Long id) {
        int result = roleService.updateRoleStatus(id);
        if (result > 0) {
            return AjaxResult.success("角色状态更新成功");
        } else {
            return AjaxResult.error("角色状态更新失败");
        }
    }

    @GetMapping("/listall")
    public AjaxResult getAllRoleList() {
        log.info("查询所有角色列表");
        return AjaxResult.success("查询成功", roleService.selectListAll());
    }
}
