package co.yixiang.mall.common.system.hystrix;


import co.yixiang.common.core.domain.R;
import co.yixiang.mall.common.system.feign.RemoteAppUserService;
import co.yixiang.mall.common.system.vo.LoginParam;
import feign.hystrix.FallbackFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用户服务降级处理
 * @author yshop
 */
@Component
public class RemoteUserFallbackFactory implements FallbackFactory<RemoteAppUserService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteUserFallbackFactory.class);

    @Override
    public RemoteAppUserService create(Throwable throwable)
    {
        log.error("商城服务调用失败:{}", throwable.getMessage());
        return new RemoteAppUserService()
        {


            @Override
            public R<Map<String, Object>> wxappAuth(LoginParam loginParam) {
                return null;
            }
        };
    }
}
