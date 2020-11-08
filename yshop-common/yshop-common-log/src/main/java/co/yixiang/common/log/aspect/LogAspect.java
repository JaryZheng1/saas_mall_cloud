/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.common.log.aspect;

import co.yixiang.common.core.utils.RequestHolder;
import co.yixiang.common.core.utils.StringUtils;
import co.yixiang.common.core.utils.ThrowableUtil;
import co.yixiang.common.security.utils.SecurityUtils;
import co.yixiang.upms.common.logging.domain.Log;
import co.yixiang.upms.common.logging.feign.RemoteLoggingService;
import co.yixiang.upms.common.logging.vo.LogVo;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * @author hupeng
 * @date 2018-11-24
 */
@Component
@Aspect
@Slf4j
public class LogAspect {

    private final RemoteLoggingService logService;

    ThreadLocal<Long> currentTime = new ThreadLocal<>();

    public LogAspect(RemoteLoggingService logService) {
        this.logService = logService;
    }

    /**
     * 配置切入点
     */
    @Pointcut("@annotation(co.yixiang.common.log.annotation.Log)")
    public void logPointcut() {
        // 该方法无方法体,主要为了让同类中其他方法使用此切入点
    }

    /**
     * 配置环绕通知,使用在方法logPointcut()上注册的切入点
     *
     * @param joinPoint join point for advice
     */
    @Around("logPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result;
        currentTime.set(System.currentTimeMillis());
        result = joinPoint.proceed();
        Log log = new Log("INFO",System.currentTimeMillis() - currentTime.get());
        currentTime.remove();
        HttpServletRequest request = RequestHolder.getHttpServletRequest();
        LogVo logVo = new LogVo();
        logVo.setUsername(getUsername());
        logVo.setIp(StringUtils.getIp(RequestHolder.getHttpServletRequest()));
        logVo.setJoinPoint(joinPoint);
        logVo.setLog(log);
        logVo.setUid(getUid());
        logService.save(logVo);
        return result;
    }

    /**
     * 配置异常通知
     *
     * @param joinPoint join point for advice
     * @param e exception
     */
    @AfterThrowing(pointcut = "logPointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        Log log = new Log("ERROR",System.currentTimeMillis() - currentTime.get());
        currentTime.remove();
        log.setExceptionDetail(ThrowableUtil.getStackTrace(e).getBytes());
        HttpServletRequest request = RequestHolder.getHttpServletRequest();
        LogVo logVo = new LogVo();
        logVo.setUsername(getUsername());
        logVo.setIp(StringUtils.getIp(RequestHolder.getHttpServletRequest()));
        logVo.setJoinPoint((ProceedingJoinPoint)joinPoint);
        logVo.setLog(log);
        logVo.setUid(getUid());
        logService.save(logVo);
    }

    public String getUsername() {
        try {
            return SecurityUtils.getUsername();
        }catch (Exception e){
            return "";
        }
    }

    public Long getUid(){
        try {
            return SecurityUtils.getLoginUser().getId();
        }catch (Exception e){
            return 0L;
        }
    }
}
