package com.alibaba.cloud.ai.dataagent.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.Role;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.entity.UserAgentRel;
import com.alibaba.cloud.ai.dataagent.exception.Service.ServiceException;
import com.alibaba.cloud.ai.dataagent.mapper.SysUserMapper;
import com.alibaba.cloud.ai.dataagent.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Log4j2
@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, User> implements UserService {

    @Autowired
    private SysUserMapper sysUserMapper;


    @Override
    public IPage<User> getUserPage(Page<User> page, String username) {
        String loginIdStr = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIdStr);
        SaSession tokenSession = StpUtil.getTokenSession();
        User user = (User)tokenSession.get("ID" + loginId);
        log.info("用户部门：{}", user.getDeptId());
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(User::getUsername, username);
        }
        if (!loginId.equals(1L)){
            queryWrapper.eq(User::getDeptId, user.getDeptId());
        }
        Page<User> userPage = sysUserMapper.selectPage(page, queryWrapper);
        QueryWrapper<User> objectQueryWrapper = new QueryWrapper<>();
        userPage.setTotal(sysUserMapper.selectCount(objectQueryWrapper));
        return userPage;
    }

    @Transactional
    @Override
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        for (Long id : ids){
            sysUserMapper.delByAgentIdsInt(id);
        }
        return sysUserMapper.deleteBatchIds(ids);
    }

    @Override
    public int updateUserStatus(Long id) {
        return sysUserMapper.updateByIds(id);
    }

    @Override
    public List<Role> getUserRoles(Long id) {
        return sysUserMapper.getUserRoles(id);
    }

    @Transactional
    @Override
    public int SaveUser(User user) {
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用状态
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        int result = sysUserMapper.insert(user);
        if (result > 0) {
            for (Long roleId : user.getRoleIds()) {
                // 添加成功，返回用户ID
                sysUserMapper.insertUserRole(Long.parseLong(user.getId()), roleId);
            }
        }
        return result;
    }

    @Transactional
    @Override
    public AjaxResult updateUser(User user) {

        user.setUpdateTime(LocalDateTime.now());
        int num = sysUserMapper.updateById(user);
        //修改角色信息
        updateUserRole(user);
        extracted(user);
        return AjaxResult.success("用户更新成功", num);
    }

    private void updateUserRole(User user) {
        // 添加成功，返回用户ID,删除用户角色
        sysUserMapper.deleteUserRole(Long.parseLong(user.getId()));
        for (Long roleId : user.getRoleIds()) {
            // 添加成功，返回用户ID
            sysUserMapper.insertUserRole(Long.parseLong(user.getId()), roleId);
        }

    }

    @Transactional
    @Override
    public AjaxResult CreateUser(User user) {
        // 判断用户名是否已存在
        User user1 = sysUserMapper.selectOne(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (user1 != null){
            throw new ServiceException("用户已存在");
        }
        sysUserMapper.insert(user);
        //关联角色
        updateUserRole(user);
        if (user.getAgentIds().size() == 0){
            return AjaxResult.success("用户创建成功");
        }
        //关联智能体
        extracted(user);
        return AjaxResult.success("用户创建成功");
    }

    @Override
    public List<Long> getUserAgent(Long userId) {
        return sysUserMapper.getUserAgent(userId);
    }

    @Override
    public List<Long> getUserRolesId(Long id) {
        return sysUserMapper.getUserRolesId(id);
    }

    /**
     * 添加用户和代理关系
     * @param user
     */
    private void extracted(User user) {
        sysUserMapper.delByAgentIdsInt(Long.parseLong(user.getId()));
        for (Long agentId : user.getAgentIds()){
            // 添加用户和代理关系
            UserAgentRel userAgentRel = new UserAgentRel();
            userAgentRel.setUserId(user.getId());
            userAgentRel.setAgentId(agentId.toString());
            userAgentRel.setDeleted(0);
            userAgentRel.setIsDefault(0);
            userAgentRel.setSort(0);
            userAgentRel.setCreateTime(LocalDateTime.now());
            sysUserMapper.inUserAgent(userAgentRel);
        }
    }

    @Override
    public int selectStatus(Long loginId) {
        return sysUserMapper.selectStatus(loginId);
    }

    @Transactional
    @Override
    public boolean deleteById(Long id) {
        sysUserMapper.delByAgentIdsInt(id);
        return removeById(id);
    }

    @Override
    public long Usercount() {
        String loginIdStr = StpUtil.getSession().getLoginId().toString();
        Long loginId = Long.parseLong(loginIdStr);
        if (loginId == 1l){
           return count();
        }
        SaSession tokenSession = StpUtil.getTokenSession();
        User user = (User) tokenSession.get("ID" + loginId);
        QueryWrapper<User> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.eq("dept_id", user.getDeptId());
        return count(objectQueryWrapper);
    }
}
