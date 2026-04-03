package com.alibaba.cloud.ai.dataagent.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.alibaba.cloud.ai.dataagent.mapper.RoleMapper;
import com.alibaba.cloud.ai.dataagent.service.RoleService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public IPage<Role> getRolePage(Page<Role> page, String roleName) {
        IPage<Role> roleIPage = roleMapper.selectPageWithCondition(page, roleName);
        QueryWrapper<Role> objectQueryWrapper = new QueryWrapper<>();
        roleIPage.setTotal(roleMapper.selectCount(objectQueryWrapper));
        return roleIPage ;
    }

    @Override
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return roleMapper.deleteBatchIds(ids);
    }

    @Override
    public int updateRoleStatus(Long id) {
        return roleMapper.updateRoleStatus(id);
    }

    @Override
    public void insertRole(String roleId, String userID) {
        int num = roleMapper.insertRoleUser(roleId, userID);
    }

    @Override
    public Object selectListAll() {
        String loginIdStr = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIdStr);
        if (loginId == 1){
            return list().stream().filter(role -> role.getStatus() == 1);
        }
        return list().stream().filter(role -> role.getStatus() == 1 && !role.getRoleCode().equals("admin"));
    }
}
