package com.alibaba.cloud.ai.dataagent.mapper;

import com.alibaba.cloud.ai.dataagent.entity.Dept;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DeptMapper extends BaseMapper<Dept> {

    /**
     * 分页查询部门列表，支持部门名称模糊查询和状态查询
     */
    IPage<Dept> selectPageWithCondition(Page<Dept> page, @Param("deptName") String deptName, @Param("status") String status);

    /**
     * 更新部门状态（启用/禁用切换）
     */
    @Update("UPDATE sys_dept SET status = CASE WHEN status = '0' THEN '1' ELSE '0' END WHERE dept_id = #{id}")
    int updateDeptStatus(@Param("id") Long id);

    /**
     * 批量删除部门（通过设置删除标志）
     */
    @Update("UPDATE sys_dept SET del_flag = '2' WHERE dept_id IN (${ids})")
    int batchDeleteDepts(@Param("ids") String ids);

    @Select("SELECT * FROM sys_dept WHERE del_flag = '0'")
    List<Dept> selectAllValidDepts();

    List<Dept> selectListAll();

    Dept selectListByDepyIdAll(Integer deptId);
}
