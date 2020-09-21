package co.yixiang.mall.common.system.feign;


import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.common.core.domain.R;
import co.yixiang.mall.common.system.hystrix.RemoteUserFallbackFactory;
import co.yixiang.mall.common.system.vo.LoginParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * APP用户服务
 *
 * @author yshop
 */
@FeignClient(contextId = "remoteAppService", value = ServiceNameConstants.APP_SERVICE, fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteAppUserService
{


    @PostMapping(value = "/wxapp/auth")
    R<Map<String, Object>> wxappAuth(@RequestBody LoginParam loginParam);
}
