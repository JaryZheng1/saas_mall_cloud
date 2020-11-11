package co.yixiang.mall.biz.txlcn.feign.fallback;

import co.yixiang.mall.biz.txlcn.feign.IRemoteTradeService;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author yshop
 */
@Slf4j
@Component
public class RemoteTradeServiceFallback implements FallbackFactory<IRemoteTradeService> {

    @Override
    public IRemoteTradeService create(Throwable throwable) {
        return null;
    }
}
