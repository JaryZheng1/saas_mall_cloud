package co.yixiang.mall.common.user.feign;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.mall.common.user.domain.YxUser;
import co.yixiang.mall.common.user.hystrix.RemoteMemberUserFallbackFactory;
import co.yixiang.mall.common.user.param.HLoginParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * 用户服务
 *
 * @author yshop
 */
@FeignClient(contextId = "remoteMemberUserService", value = ServiceNameConstants.MALL_SERVICE, fallbackFactory = RemoteMemberUserFallbackFactory.class)
public interface RemoteMemberUserService
{
    /**
     * 通过用户名查询用户信息
     *
     * @param loginParam LoginParam
     * @return 结果
     */
    @PostMapping(value = "/api/auth/login")
    public ApiResult<YxUser> HLogin(HLoginParam loginParam);

    /**
     * 通过用户名查询用户信息
     *
     * @param username username
     * @return 结果
     */
    @GetMapping(value = "/api/auth/getUserInfo/{username}")
    public ApiResult<YxUser> getUserInfo(@PathVariable("username") String username);
}
