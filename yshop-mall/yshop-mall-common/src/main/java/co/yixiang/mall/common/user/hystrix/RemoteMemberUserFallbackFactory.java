package co.yixiang.mall.common.user.hystrix;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.domain.R;
import co.yixiang.mall.common.user.domain.YxUser;
import co.yixiang.mall.common.user.dto.YxUserDto;
import co.yixiang.mall.common.user.feign.RemoteMemberUserService;
import co.yixiang.mall.common.user.param.HLoginParam;
import co.yixiang.mall.common.user.param.RegParam;
import feign.hystrix.FallbackFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 用户服务降级处理
 * @author yshop
 */
@Component
public class RemoteMemberUserFallbackFactory implements FallbackFactory<RemoteMemberUserService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteMemberUserFallbackFactory.class);

    @Override
    public RemoteMemberUserService create(Throwable throwable)
    {
        log.error("用户服务调用失败:{}", throwable.getMessage());

        return new RemoteMemberUserService()
        {
            @Override
            public ApiResult<YxUser> HLogin(HLoginParam loginParam) {
                return null;
            }

            @Override
            public ApiResult<YxUser> getUserInfo(String username) {
                return null;
            }
        };
    }
}
