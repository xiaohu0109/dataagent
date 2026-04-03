package com.alibaba.cloud.ai.dataagent.service;

import cn.hutool.core.lang.tree.Tree;
import com.alibaba.cloud.ai.dataagent.entity.Dept;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface DeptService extends IService<Dept> {

    /**
     * 分页查询部门列表
     * @param page 分页参数
     * @param deptName 部门名称（可选，用于模糊查询）
     * @param status 部门状态（可选，用于精确查询）
     * @return 分页结果
     */
    IPage<Tree<Long>> getDeptPage(Page<Dept> page, String deptName, String status);

    /**
     * 批量删除部门
     * @param ids 部门ID列表
     * @return 删除的数量
     */
    int batchDelete(List<Long> ids);

    /**
     * 更新部门状态（启用/禁用切换）
     * @param id 部门ID
     * @return 更新影响的行数
     */
    int updateDeptStatus(Long id);

    /**
     * 创建新部门
     * @param dept 部门信息
     * @return AjaxResult结果
     */
    Object createDept(Dept dept);

    /**
     * 更新部门信息
     * @param dept 部门信息
     * @return AjaxResult结果
     */
    Object updateDept(Dept dept);

    List<Tree<Long>> getDeptAll();
}
