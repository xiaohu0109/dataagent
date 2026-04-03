package com.alibaba.cloud.ai.dataagent.controller;

import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.entity.LoginDto;
import com.alibaba.cloud.ai.dataagent.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api")
@RestController
public class LoginController {
    @Autowired
    private LoginService loginService;


    @PostMapping("/login")
    public AjaxResult doLogin(@RequestBody LoginDto loginDto) {
        // 生成令牌
        return loginService.Login(loginDto);
    }

    @PostMapping("/register")
    public AjaxResult register(@RequestBody LoginDto registerDto) {
        try {

            return loginService.register(registerDto);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

}
