/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.common.security.service.impl;

import co.yixiang.common.core.domain.R;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.security.domain.JwtUser;
import co.yixiang.common.security.service.MyUserDetailsService;
import co.yixiang.mall.common.system.feign.RemoteAppUserService;
import co.yixiang.mall.common.system.vo.LoginParam;
import co.yixiang.upms.common.system.dto.DeptSmallDto;
import co.yixiang.upms.common.system.dto.JobSmallDto;
import co.yixiang.upms.common.system.dto.UserDto;
import co.yixiang.upms.common.system.feign.RemoteUserService;
import co.yixiang.upms.common.system.vo.UserInfo;
import lombok.AllArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author hupeng
 * @date 2018-11-22
 */
@Service
@AllArgsConstructor
public class MyUserDetailsServiceImpl implements MyUserDetailsService {


    private final RemoteUserService remoteUserService;

    private final RemoteAppUserService remoteAppUserService;

    private final CacheManager cacheManager;
    @Override
    public UserDetails loadUserByUsername(String username){
        R<UserInfo> userInfo = remoteUserService.getUserInfo(username);

        UserDto user = userInfo.getData().getUserDto();

        Set<String> permissions = userInfo.getData().getPermissions();
        Collection<SimpleGrantedAuthority> simpleGrantedAuthorities =
                permissions.stream().map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
        if (user == null) {
            throw new BadRequestException("账号不存在");
        } else {
            if (!user.getEnabled()) {
                throw new BadRequestException("账号未激活");
            }
            return createJwtUser(user,simpleGrantedAuthorities);
        }
    }

    private UserDetails createJwtUser(UserDto user,Collection<SimpleGrantedAuthority> simpleGrantedAuthorities) {
        return new JwtUser(
                user.getId(),
                user.getUsername(),
                user.getNickName(),
                user.getSex(),
                user.getPassword(),
                user.getAvatar(),
                user.getEmail(),
                user.getPhone(),
                Optional.ofNullable(user.getDept()).map(DeptSmallDto::getName).orElse(null),
                Optional.ofNullable(user.getJob()).map(JobSmallDto::getName).orElse(null),
                simpleGrantedAuthorities,
                user.getEnabled(),
                user.getCreateTime(),
                user.getLastPasswordResetTime()
        );
    }

    @Override
    public UserDetails loadUserByApp(String code) {
        LoginParam loginParam =new LoginParam();
        remoteAppUserService.wxappAuth(loginParam);
        return null;
    }


}
