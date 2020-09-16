package co.yixiang.weixin.common.system.feign;


import cn.hutool.system.UserInfo;
import co.yixiang.common.core.constant.ServiceNameConstants;
import co.yixiang.common.core.domain.R;
import co.yixiang.weixin.common.system.hystrix.RemoteUserFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户服务
 *
 * @author yshop
 */
@FeignClient(contextId = "remoteWeinxinService", value = ServiceNameConstants.WEIXIN_SERVICE, fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserService
{
    /**
     * 通过用户名查询用户信息
     *
     * @param username 用户名
     * @return 结果
     */
    @GetMapping(value = "/user/info/{username}",consumes="application/json", headers = {"Accept=application/json", "Content-Type=application/json"})
     R<UserInfo> getUserInfo(@PathVariable("username") String username);
}
