//package co.yixiang.upms.common.logging.feign;
//
//
//import co.yixiang.common.core.constant.ServiceNameConstants;
//import co.yixiang.common.core.domain.R;
//import co.yixiang.upms.common.system.hystrix.RemoteUserFallbackFactory;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
///**
// * 日志服务
// *
// * @author yshop
// */
//@FeignClient(contextId = "remoteLoggingService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteUserFallbackFactory.class)
//public interface RemoteLoggingService
//{
//    /**
//     * 通过用户名查询用户信息
//     *
//     * @param username 用户名
//     * @return 结果
//     */
//    @PostMapping(value = "/logs/save/",consumes="application/json", headers = {"Accept=application/json", "Content-Type=application/json"})
//    R save(@RequestParam("username") String username, @RequestParam("ip") String ip,  @RequestParam("joinPoint")ProceedingJoinPoint joinPoint,@RequestParam("log")co.yixiang.upms.common.logging.domain.Log log, @RequestParam("uid")Long uid);
//}
