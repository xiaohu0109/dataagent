package com.alibaba.cloud.ai.dataagent.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.cloud.ai.dataagent.Utils.RsaUtils;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.LoginDto;
import com.alibaba.cloud.ai.dataagent.entity.User;
import com.alibaba.cloud.ai.dataagent.exception.Service.LoginException;
import com.alibaba.cloud.ai.dataagent.mapper.SysUserMapper;
import com.alibaba.cloud.ai.dataagent.service.LoginService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Log4j2
@Service
public class LoginImpl implements LoginService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Resource
    private RoleImpl roleService;

    @Override
    public AjaxResult Login(LoginDto loginDto) {
        log.info("用户登录{}", loginDto);
        Assert.notNull(loginDto.getUsername(), "用户名不能为空");
        Assert.notNull(loginDto.getPassword(), "密码不能为空");
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("username", loginDto.getUsername());
        queryWrapper.eq("status", 1);
        User user = sysUserMapper.selectOne(queryWrapper);
        log.info("用户信息{}", user);
        if (user == null) {
            throw new LoginException("用户不存在或状态不能登录");
        }
        if (macher(user.getPassword(), loginDto.getPassword())){
            throw new LoginException("密码错误");
        }
        StpUtil.login(user.getId());
        // 查询用户权限
        user.setPermissions(sysUserMapper.searchUserPermissions(Long.parseLong(user.getId())));
        // 查询用户角色
        user.setRoles(sysUserMapper.searchUserRole(Long.parseLong(user.getId())));
        //持久化用户信息
        StpUtil.getTokenSession().set("ID" + user.getId(), user);
        AjaxResult ajaxResult = new AjaxResult();
        ajaxResult.put("code", 200);
        ajaxResult.put("msg", "登录成功");
        ajaxResult.put("isAdmin", user.getRoles().contains("admin")|| user.getRoles().contains("manager"));
        ajaxResult.put("token", StpUtil.getTokenValue());
        ajaxResult.put("avatar", user.getAvatar());
        ajaxResult.put("username", user.getUsername());
        return ajaxResult;
    }

    private boolean macher(String userPassword, String dtoPassword) {

        try {
            if (!RsaUtils.decryptByPrivateKey(userPassword).equals(RsaUtils.decryptByPrivateKey(dtoPassword))) {
                return true;
            }else return false;
        }catch (Exception e){
            log.error("密码解析失败{}", e.getMessage());
            throw new LoginException("密码解析失败");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public AjaxResult register(LoginDto registerDto) {
        log.info("用户注册{}", registerDto);
        // 参数校验
        Assert.notNull(registerDto.getUsername(), "用户名不能为空");
        Assert.notNull(registerDto.getPassword(), "密码不能为空");

        // 检查用户是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", registerDto.getUsername());
        User existingUser = sysUserMapper.selectOne(queryWrapper);

        if (existingUser != null) {
            throw new LoginException("用户名已存在");
        }
        // 创建新用户
        User newUser = new User();
        newUser.setUsername(registerDto.getUsername());
        // 存储加密密码
        newUser.setPassword(registerDto.getPassword());
        newUser.setStatus(1);
        // 保存用户
        int result = sysUserMapper.insert(newUser);
        log.info("用户注册结果{}", result);
        //注册的所有用户都是普通用户
        roleService.insertRole("2", newUser.getId().toString());

        if (result <= 0) {
            throw new LoginException("注册失败");
        }
        // 自动登录并返回token
        StpUtil.login(newUser.getId());
        AjaxResult ajaxResult = new AjaxResult();
        ajaxResult.put("code", 200);
        ajaxResult.put("msg", "登录成功");
        ajaxResult.put("isAdmin", false);
        ajaxResult.put("token", StpUtil.getTokenValue());
        return ajaxResult;
    }

}
