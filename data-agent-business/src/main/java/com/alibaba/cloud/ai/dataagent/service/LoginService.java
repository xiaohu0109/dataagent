package com.alibaba.cloud.ai.dataagent.service;

import cn.dev33.satoken.stp.SaTokenInfo;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.LoginDto;

public interface LoginService {

    AjaxResult Login(LoginDto loginDto);

    AjaxResult register(LoginDto registerDto);
}
