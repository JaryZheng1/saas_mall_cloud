package co.yixiang.common.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * 我的用户详细信息服务
 */
public interface MyUserDetailsService extends UserDetailsService {

    /**
     * app登录
     *
     * @param code 代码
     * @return {@link UserDetails}
     */
    UserDetails loadUserByApp(String code);

}
