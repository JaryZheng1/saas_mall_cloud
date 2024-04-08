package co.yixiang.common.security.utils;

import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.core.utils.SpringContextHolder;
import co.yixiang.common.security.domain.JwtUser;
//import co.yixiang.common.security.service.MyUserDetailsService;
import co.yixiang.common.security.service.BaseUserDetailService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 权限获取工具类
 *
 * @author yshop
 */
public class SecurityUtils
{
    public static UserDetails getUserDetails() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BadRequestException(HttpStatus.UNAUTHORIZED, "当前登录状态过期");
        }
        if (authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            BaseUserDetailService userDetailsService = SpringContextHolder.getBean(BaseUserDetailService.class);
            return userDetailsService.loadUserByUsername(userDetails.getUsername());
        }
        throw new BadRequestException(HttpStatus.UNAUTHORIZED, "找不到当前登录的信息");
    }

    /**
     * 获取Authentication
     */
    public static Authentication getAuthentication()
    {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取用户
     */
    public static String getUsername()
    {
        return getLoginUser().getUsername();
    }

    /**
     * 获取用户
     */
    public static JwtUser getLoginUser(Authentication authentication)
    {
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtUser)
        {
            return (JwtUser) principal;
        }
        return null;
    }

    /**
     * 获取用户uid
     *
     * @return {@link Long}
     */
    public static Long getUid()
    {
        JwtUser loginUser = getLoginUser();
        if (loginUser == null) {
            return 0L;
        }
        return loginUser.getId();
    }

    /**
     * 获取用户
     */
    public static JwtUser getLoginUser()
    {
        Authentication authentication = getAuthentication();
        if (authentication == null)
        {
            return null;
        }
        return getLoginUser(authentication);
    }

    /**
     * 生成BCryptPasswordEncoder密码
     *
     * @param password 密码
     * @return 加密字符串
     */
    public static String encryptPassword(String password)
    {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.encode(password);
    }

    /**
     * 判断密码是否相同
     *
     * @param rawPassword 真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword)
    {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 是否为管理员
     *
     * @param userId 用户ID
     * @return 结果
     */
    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }
}
