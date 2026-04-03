package com.alibaba.cloud.ai.dataagent.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.alibaba.cloud.ai.dataagent.entity.AjaxResult;
import com.alibaba.cloud.ai.dataagent.exception.Service.LoginException;
import com.alibaba.cloud.ai.dataagent.exception.Service.ServiceException;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @RestControllerAdvice 注解说明
 * 作用域：类级别注解
 * 功能：这是 Spring Framework 提供的一个特殊注解，用于统一处理整个应用程序中的异常
 * 组合特性：@RestControllerAdvice 是 @ControllerAdvice 和 @ResponseBody 的组合注解
 * 主要用途
 * 全局异常处理：可以捕获整个应用程序中抛出的异常，而不需要在每个控制器中单独处理
 * 统一响应格式：配合 @ResponseBody，能够统一返回 JSON 格式的错误响应
 * 集中管理：将所有的异常处理逻辑集中在一处，提高代码的可维护性
 * 工作原理
 * 当控制器（@Controller 或 @RestController）中的方法抛出异常时，Spring 会查找带有 @RestControllerAdvice 注解的类，并执行相应的异常处理方法。
 * 通常会配合 @ExceptionHandler 注解来定义具体的异常处理方法。
 */
@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e) {
        return AjaxResult.error("服务器内部错误：" + e.getMessage());
    }

    @ExceptionHandler(ServiceException.class) //监察 ServiceException
    public AjaxResult handleServiceException(ServiceException e) {
        log.error("ServiceException"+e.getMessage(),e);
        return AjaxResult.error(e.getMessage());
    }

    @ExceptionHandler(LoginException.class) //监察 ServiceException
    public AjaxResult handleLoginException(LoginException e) {
        log.error("登录错误:"+e.getMessage(),e);
        return AjaxResult.error(e.getMessage());
    }


}
