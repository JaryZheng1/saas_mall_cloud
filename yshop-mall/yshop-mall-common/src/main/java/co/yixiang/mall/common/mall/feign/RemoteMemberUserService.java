package co.yixiang.mall.common.mall.feign;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.hystrix.RemoteMemberUserFallbackFactory;
import co.yixiang.mall.common.mall.param.HLoginParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * 用户服务
 *
 * @author yshop
 */
@Component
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
    ApiResult<YxUser> HLogin(HLoginParam loginParam);

    /**
     * 通过用户名查询用户信息
     *
     * @param username username
     * @return 结果
     */
    @GetMapping(value = "/api/auth/getUserInfo/{username}")
    ApiResult<YxUser> getUserInfo(@PathVariable("username") String username);

    /**
     * 根据用户id获取用户信息
     * @param uid
     * @return
     */
    @GetMapping(value = "/yxUser/getUserByUid")
    YxUser getUserByUid(@RequestParam Long uid);

    /**
     * 修改用户
     * @param yxUser
     */
    @PostMapping("/user/updateById")
    void updateById(@RequestBody YxUser yxUser);

}
