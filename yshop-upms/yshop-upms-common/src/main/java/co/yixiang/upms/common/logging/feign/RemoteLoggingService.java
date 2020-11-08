package co.yixiang.upms.common.logging.feign;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.upms.common.logging.hystix.RemoteLoggingFallbackFactory;
import co.yixiang.upms.common.logging.vo.LogVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 日志服务
 *
 * @author yshop
 */
@FeignClient(contextId = "remoteLoggingService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteLoggingFallbackFactory.class)
public interface RemoteLoggingService
{
    /**
     * 通过用户名查询用户信息
     *
     * @return 结果
     */
    @PostMapping(value = "/logs/save/")
    ApiResult save(@RequestBody LogVo logVo);
}
