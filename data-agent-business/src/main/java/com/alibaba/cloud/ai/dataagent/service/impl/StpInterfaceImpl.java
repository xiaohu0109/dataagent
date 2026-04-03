package com.alibaba.cloud.ai.dataagent.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.mapper.SysUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Log4j2
@Service
class StpInterfaceImpl implements StpInterface {
    @Resource
    private SysUserMapper userDao;

    /**
     * 返回一个用户所拥有的权限集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        User user = getUser(loginId);
        log.info("用户权限：{}", user.getPermissions());
        return user.getPermissions();
    }


    /**
     * 返回一个用户所拥有的角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginKey) {
        User user = getUser(loginId);
        log.info("用户角色：{}", user.getRoles());
        return user.getRoles();
    }
    public User getUser(Object loginId) {
        SaSession tokenSession = StpUtil.getTokenSession();
        User user = (User)tokenSession.get("ID" + loginId);
        return user;
    }
}
