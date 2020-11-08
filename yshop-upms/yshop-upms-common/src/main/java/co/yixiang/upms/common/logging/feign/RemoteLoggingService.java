package co.yixiang.upms.common.logging.feign;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.upms.common.logging.hystix.RemoteLoggingFallbackFactory;
import co.yixiang.upms.common.logging.vo.LogVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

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
    @RequestMapping(value = "/logs/save", method = RequestMethod.POST,consumes="application/json", headers = {"Accept=application/json", "Content-Type=application/json"})
    ApiResult save(@RequestBody LogVo logVo);
}
