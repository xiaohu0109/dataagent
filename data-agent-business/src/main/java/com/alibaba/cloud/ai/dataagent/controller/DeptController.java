package com.alibaba.cloud.ai.dataagent.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.Dept;
import com.alibaba.cloud.ai.dataagent.service.DeptService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Log4j2
@RequestMapping("/api/dept")
@RestController
public class DeptController {

    @Autowired
    private DeptService deptService;

    /**
     * 分页查询部门列表
     * 支持按部门名称模糊查询和状态查询
     */
    @SaIgnore
    @GetMapping("/list")
    public AjaxResult getDeptList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String status) {
        Page<Dept> page = new Page<>(pageNum, pageSize);
        return AjaxResult.success("查询成功", deptService.getDeptPage(page, deptName, status));
    }

    /**
     * 根据ID获取部门详情
     */
    @GetMapping("/{id}")
    public AjaxResult getDeptById(@PathVariable Long id) {
        Dept dept = deptService.getById(id);
        if (dept == null) {
            return AjaxResult.error("部门不存在");
        }
        return AjaxResult.success("查询成功", dept);
    }

    /**
     * 创建新部门
     */
    @PostMapping
    public AjaxResult createDept(@RequestBody Dept dept) {
        return (AjaxResult) deptService.createDept(dept);
    }

    /**
     * 更新部门信息
     */
    @PutMapping
    public AjaxResult updateDept(@RequestBody Dept dept) {
        return (AjaxResult) deptService.updateDept(dept);
    }

    /**
     * 删除单个部门
     */
    @DeleteMapping("/{id}")
    public AjaxResult deleteDept(@PathVariable Long id) {
        Dept dept = deptService.getById(id);
        if (dept == null) {
            return AjaxResult.error("部门不存在");
        }

        // 逻辑删除，更新删除标志
        dept.setDelFlag("2");
        boolean result = deptService.updateById(dept);
        if (result) {
            return AjaxResult.success("部门删除成功");
        } else {
            return AjaxResult.error("部门删除失败");
        }
    }

    /**
     * 批量删除部门
     */
    @DeleteMapping("/batch")
    public AjaxResult batchDeleteDepts(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return AjaxResult.error("请选择要删除的部门");
        }
        int count = deptService.batchDelete(ids);
        return AjaxResult.success("成功删除" + count + "个部门");
    }

    /**
     * 修改部门状态
     */
    @PatchMapping("/{id}/status")
    public AjaxResult updateDeptStatus(@PathVariable Long id) {
        int result = deptService.updateDeptStatus(id);
        if (result > 0) {
            return AjaxResult.success("部门状态更新成功");
        } else {
            return AjaxResult.error("部门状态更新失败");
        }
    }
    @SaIgnore
    @GetMapping("/all")
    public AjaxResult getDeptAll(){
        return AjaxResult.success(deptService.getDeptAll());
    }
}
