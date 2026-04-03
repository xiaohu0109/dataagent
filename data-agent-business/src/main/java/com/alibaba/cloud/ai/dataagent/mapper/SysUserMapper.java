package com.alibaba.cloud.ai.dataagent.mapper;

import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.entity.UserAgentRel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<User> {
    // 查询用户权限集合
    public List<String> searchUserPermissions(Long userId);

    // 查询用户角色集合
    public List<String> searchUserRole(Long userId);

    @Update("update sys_user set status = 1-status where id = #{id}")
    int updateByIds(Long id);

    List<Role> getUserRoles(Long userId);

    int insertUserRole(Long userID, Long roleId);

    int deleteUserRole(Long userID);

    @Insert("""
			INSERT INTO user_agent_rel (user_id, agent_id, is_default, create_time, deleted)
			VALUES (#{userId}, #{agentId}, #{isDefault}, #{createTime}, #{deleted})
			""")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int inUserAgent(UserAgentRel userAgentRel);
    @Delete("""
			delete from user_agent_rel where user_id = #{userId}
			""")
    int delByAgentIdsInt(Long userId);



    List<Long> getUserAgent(Long userId);

    List<Long> getUserRolesId(Long userId);

    int selectStatus(Long loginId);
}
