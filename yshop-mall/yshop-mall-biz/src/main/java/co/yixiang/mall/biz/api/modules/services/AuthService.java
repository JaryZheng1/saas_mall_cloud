/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.api.modules.services;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.enums.AppFromEnum;
import co.yixiang.common.core.utils.EncryptUtils;
import co.yixiang.common.core.utils.RequestHolder;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.core.utils.StringUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.biz.shop.service.YxSystemAttachmentService;
import co.yixiang.mall.biz.user.service.YxUserService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.dto.WechatUserDto;
import co.yixiang.mall.common.mall.param.RegParam;
import co.yixiang.mall.common.mall.vo.OnlineUser;
import co.yixiang.mall.common.shop.domain.YxSystemAttachment;
import co.yixiang.weixin.common.weixin.feign.RemoteWeixinService;
import co.yixiang.weixin.common.weixin.vo.LoginParam;
import co.yixiang.weixin.common.weixin.vo.OauthPhone;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static co.yixiang.common.core.constant.ShopConstants.YSHOP_ONE_NUM;

/**
 * @ClassName 登陆认证服务类
 * @Author hupeng <610796224@qq.com>
 * @Date 2020/6/14
 **/
@Slf4j
@Service
public class AuthService {

    private final YxUserService userService;
    private final RedisUtils redisUtils;
    private final YxSystemAttachmentService systemAttachmentService;
    private final RemoteWeixinService weixinService;
    private final PasswordEncoder passwordEncoder;
    private static Integer expiredTimeIn;
    @Value("${yshop.security.token-expired-in}")
    public void setExpiredTimeIn(Integer expiredTimeIn) {
        AuthService.expiredTimeIn = expiredTimeIn;
    }
    public AuthService(YxUserService userService, RedisUtils redisUtils, YxSystemAttachmentService systemAttachmentService, RemoteWeixinService weixinService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.redisUtils = redisUtils;
        this.systemAttachmentService = systemAttachmentService;
        this.weixinService = weixinService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 小程序登陆
     * @param loginParam loginParam
     * @return long
     */
    @Transactional
//    @LcnTransaction
    public YxUser wxappLogin(LoginParam loginParam) {
        String tenantId= TenantContextHandler.getTenantId();
        String spread = loginParam.getSpread();
        try {
            //读取redis配置
            String appId = redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId));
            String secret = redisUtils.getY(ShopKeyUtils.getWxAppSecret(tenantId));
            if (StrUtil.isBlank(appId) || StrUtil.isBlank(secret)) {
                throw new YshopException("请先配置小程序");
            }

            OauthPhone sessionResult = weixinService.wxMaOauth(loginParam);

            YxUser yxUser = userService.getOne(Wrappers.<YxUser>lambdaQuery()
                    .eq(YxUser::getPhone, sessionResult.getPhone()),false);

            if (ObjectUtil.isNull(yxUser)) {

                //兼容旧系统
                yxUser = this.userService.getOne(Wrappers.<YxUser>lambdaQuery()
                        .eq(YxUser::getUsername, sessionResult.getOpenId()), false);

                if (ObjectUtil.isNull(yxUser)) {
                    //过滤掉表情
                    String ip = RequestHolder.getClientIP();
                    yxUser = YxUser.builder()
                            .username(sessionResult.getPhone())
                            .phone(sessionResult.getPhone())
                            .addIp(ip)
                            .lastIp(ip)
                            .password(passwordEncoder.encode(ShopConstants.YSHOP_DEFAULT_PWD))
                            .userType(AppFromEnum.ROUNTINE.getValue())
                            .build();

                    //构建微信用户
                    WechatUserDto wechatUserDTO = WechatUserDto.builder()
                            // .nickname(sessionResult.getNickName())
                            .routineOpenid(sessionResult.getOpenId())
                            .unionId(sessionResult.getUnionId())
                            .sex(YSHOP_ONE_NUM)
                            .build();

                    yxUser.setWxProfile(wechatUserDTO);

                    this.userService.save(yxUser);
                } else {
                    yxUser.setUsername(sessionResult.getPhone());
                    yxUser.setPhone(sessionResult.getPhone());
                    this.userService.updateById(yxUser);
                }
            } else {
                WechatUserDto wechatUser =yxUser.getWxProfile();
                if ((StrUtil.isBlank(wechatUser.getRoutineOpenid()) && StrUtil.isNotBlank(sessionResult.getOpenId()))
                        || (StrUtil.isBlank(wechatUser.getUnionId()) && StrUtil.isNotBlank(sessionResult.getUnionId()))) {
                    wechatUser.setRoutineOpenid(sessionResult.getUnionId());
                    wechatUser.setUnionId(sessionResult.getUnionId());

                    yxUser.setWxProfile(wechatUser);

                }
                yxUser.setUserType(AppFromEnum.ROUNTINE.getValue());
                userService.updateById(yxUser);
            }
            userService.setSpread(spread, yxUser.getUid());
            redisUtils.set(ShopConstants.YSHOP_MINI_SESSION_KET + sessionResult.getPhone(), sessionResult.getSessionKey());
            return yxUser;
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new YshopException(e.toString());
        }


    }

    /**
     * 小程序登陆
     *
     * @param loginParam loginParam
     * @param uid
     * @param sessionKey
     * @return long
     */
    @Transactional(rollbackFor = Exception.class)
    public YxUser loginAuth(LoginParam loginParam,Long uid,String sessionKey) {
        String tenantId= TenantContextHandler.getTenantId();
        String spread = loginParam.getSpread();
        //读取redis配置
        String appId = redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId));
        String secret = redisUtils.getY(ShopKeyUtils.getWxAppSecret(tenantId));
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(secret)) {
            throw new YshopException("请先配置小程序");
        }
        OauthPhone sessionResult = weixinService.wxMaOauth(loginParam);
        //WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(code);

        String openid = sessionResult.getOpenId();
        //如果开启了UnionId
        if (StrUtil.isNotBlank(sessionResult.getUnionId())) {
            openid = sessionResult.getOpenId();
        }

        YxUser yxUser = userService.getById(uid);
        //过滤掉表情
        String ip = RequestHolder.getClientIP();
        if(StringUtils.isNotBlank(sessionResult.getNickName())){
            yxUser.setNickname(sessionResult.getNickName());
            yxUser.setAvatar(sessionResult.getAvatarUrl());
        }
        yxUser.setLastIp(ip);
        //构建微信用户
        WechatUserDto wechatUserDTO = yxUser.getWxProfile();
        wechatUserDTO.setOpenid(openid);
        wechatUserDTO.setRoutineOpenid(openid);
        yxUser.setWxProfile(wechatUserDTO);
        userService.updateById(yxUser);
        userService.setSpread(spread, yxUser.getUid());
        return yxUser;
    }

    /**
     * 公众号登陆
     * @param code code码
     * @param spread 上级用户
     * @return uid
     */
    @Transactional
//    @LcnTransaction
    public YxUser wechatLogin(String code,String spread){
        try {
            WxOAuth2UserInfo wxMpUser = weixinService.wxMpOauth(code);
            String openid = wxMpUser.getOpenid();

            //如果开启了UnionId
            if (StrUtil.isNotBlank(wxMpUser.getUnionId())) {
                openid = wxMpUser.getUnionId();
            }

            YxUser yxUser = userService.getOne(Wrappers.<YxUser>lambdaQuery()
                    .eq(YxUser::getUsername,openid),false);

            //long uid = 0;
            YxUser returnUser = null;
            if(yxUser == null){
                //过滤掉表情
                String nickname = wxMpUser.getNickname();
                log.info("昵称：{}", nickname);
                //用户保存
                String ip = RequestHolder.getClientIP();
                YxUser user = YxUser.builder()
                        .username(openid)
                        .nickname(nickname)
                        .avatar(wxMpUser.getHeadImgUrl())
                        .password(passwordEncoder.encode(ShopConstants.YSHOP_DEFAULT_PWD))
                        .addIp(ip)
                        .lastIp(ip)
                        .userType(AppFromEnum.WECHAT.getValue())
                        .build();

                //构建微信用户
                WechatUserDto wechatUserDTO = WechatUserDto.builder()
                        .nickname(nickname)
                        .openid(wxMpUser.getOpenid())
                        .unionId(wxMpUser.getUnionId())
                        .sex(wxMpUser.getSex())
                        .city(wxMpUser.getCity())
                        .province(wxMpUser.getProvince())
                        .country(wxMpUser.getCountry())
                        .headimgurl(wxMpUser.getHeadImgUrl())
                        .build();

                user.setWxProfile(wechatUserDTO);
                userService.save(user);

                returnUser = user;
            }else{
                returnUser = yxUser;
                WechatUserDto wechatUser = yxUser.getWxProfile();
                if((StrUtil.isBlank(wechatUser.getOpenid()) && StrUtil.isNotBlank(wxMpUser.getOpenid()))
                        || (StrUtil.isBlank(wechatUser.getUnionId()) && StrUtil.isNotBlank(wxMpUser.getUnionId()))){
                    wechatUser.setOpenid(wxMpUser.getOpenid());
                    wechatUser.setUnionId(wxMpUser.getUnionId());

                    yxUser.setWxProfile(wechatUser);
                }

                yxUser.setUserType(AppFromEnum.WECHAT.getValue());
                userService.updateById(yxUser);

            }

            userService.setSpread(spread,returnUser.getUid());

            log.error("spread:{}",spread);

            return returnUser;

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new YshopException(e.toString());
        }
    }


    /**
     * 注册
     * @param param RegDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegParam param){

        String account = param.getAccount();
        String ip = RequestHolder.getClientIP();
        YxUser user = YxUser.builder()
                .username(account)
                .nickname(account)
                .password(passwordEncoder.encode(param.getPassword()))
                .phone(account)
                .avatar(ShopConstants.YSHOP_DEFAULT_AVATAR)
                .addIp(ip)
                .lastIp(ip)
                .userType(AppFromEnum.H5.getValue())
                .build();

        this.userService.save(user);

        //设置推广关系
        if (StrUtil.isNotBlank(param.getInviteCode())) {
            YxSystemAttachment systemAttachment = systemAttachmentService.getByCode(param.getInviteCode());
            if(systemAttachment != null){
                this.userService.setSpread(String.valueOf(systemAttachment.getUid()),
                        user.getUid());
            }
        }

    }


    /**
     * 保存在线用户信息
     * @param yxUser /
     * @param token /
     * @param request /
     */
    public void save(YxUser yxUser, String token, HttpServletRequest request){
        String job = "yshop开发工程师";
        String ip = StringUtils.getIp(request);
        String browser = StringUtils.getBrowser(request);
        String address = StringUtils.getCityInfo(ip);
        OnlineUser onlineUser = null;
        try {
            onlineUser = new OnlineUser(yxUser.getUsername(), yxUser.getNickname(), job, browser ,
                    ip, address, EncryptUtils.desEncrypt(token), new Date());
        } catch (Exception e) {
            e.printStackTrace();
        }
        redisUtils.set(ShopConstants.YSHOP_APP_LOGIN_USER + token, onlineUser, AuthService.expiredTimeIn);
    }

    /**
     * 检测用户是否在之前已经登录，已经登录踢下线
     * @param userName 用户名
     */
    public void checkLoginOnUser(String userName, String igoreToken){
        List<OnlineUser> onlineUsers = this.getAll(userName);
        if(onlineUsers ==null || onlineUsers.isEmpty()){
            return;
        }
        System.out.println("onlineUsers:"+onlineUsers);
        for(OnlineUser onlineUser:onlineUsers){
            if(onlineUser.getUserName().equals(userName)){
                try {
                    String token = EncryptUtils.desDecrypt(onlineUser.getKey());
                    if(StringUtils.isNotBlank(igoreToken)&&!igoreToken.equals(token)){
                        this.kickOut(onlineUser.getKey());
                    }else if(StringUtils.isBlank(igoreToken)){
                        this.kickOut(onlineUser.getKey());
                    }
                } catch (Exception e) {
                    log.error("checkUser is error",e);
                }
            }
        }
    }

    /**
     * 踢出用户
     * @param key /
     */
    public void kickOut(String key) throws Exception {
        key = ShopConstants.YSHOP_APP_LOGIN_USER + EncryptUtils.desDecrypt(key);
        redisUtils.del(key);

    }

    /**
     * 退出登录
     * @param token /
     */
    public void logout(String token) {
        String key = ShopConstants.YSHOP_APP_LOGIN_USER + token;
        redisUtils.del(key);
    }

    /**
     * 查询全部数据，不分页
     * @param filter /
     * @return /
     */
    private List<OnlineUser> getAll(String filter){
        List<String> keys = null;
        keys = redisUtils.scan(ShopConstants.YSHOP_APP_LOGIN_USER + "*");

        Collections.reverse(keys);
        List<OnlineUser> onlineUsers = new ArrayList<>();
        for (String key : keys) {
            OnlineUser onlineUser = (OnlineUser) redisUtils.get(key);
            if(StringUtils.isNotBlank(filter)){
                if(onlineUser.toString().contains(filter)){
                    onlineUsers.add(onlineUser);
                }
            } else {
                onlineUsers.add(onlineUser);
            }
        }
        onlineUsers.sort((o1, o2) -> o2.getLoginTime().compareTo(o1.getLoginTime()));
        return onlineUsers;
    }



}
