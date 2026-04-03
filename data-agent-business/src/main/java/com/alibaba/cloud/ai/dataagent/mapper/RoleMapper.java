package com.alibaba.cloud.ai.dataagent.mapper;

import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 自定义分页查询
     */
    IPage<Role> selectPageWithCondition(Page<Role> page, @Param("roleName") String roleName);



    /**
     * 更新角色状态（启用/禁用切换）
     */
    @Update("UPDATE sys_role SET status = CASE WHEN status = 1 THEN 0 ELSE 1 END WHERE id = #{id}")
    int updateRoleStatus(@Param("id") Long id);
    int insertRoleUser(String roleID, String userID);
}
