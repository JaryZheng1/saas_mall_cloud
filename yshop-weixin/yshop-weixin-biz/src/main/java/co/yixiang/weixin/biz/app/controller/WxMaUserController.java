/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.weixin.biz.app.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.log.annotation.AppLog;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.security.utils.SecurityUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.common.feign.RemoteMemberUserService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.weixin.biz.app.param.BindPhoneParam;
import co.yixiang.weixin.biz.app.param.WxPhoneParam;
import co.yixiang.weixin.biz.config.WxMaConfiguration;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author hupeng
 * @date 2020/02/07
 */
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Api(value = "微信其他", tags = "微信:微信其他", description = "微信其他")
public class WxMaUserController {

    private final RemoteMemberUserService userService;
    private final RedisUtils redisUtils;

    @AppLog(value = "公众号绑定手机号", type = 1)
    @PostMapping("/binding")
    @ApiOperation(value = "公众号绑定手机号", notes = "公众号绑定手机号")
//    @LcnTransaction
    @GlobalTransactional
    public ApiResult<String> verify(@Validated @RequestBody BindPhoneParam param) {
        Object codeObj = redisUtils.get("code_" + param.getPhone());
        if(codeObj == null){
            return ApiResult.fail("请先获取验证码");
        }
        String code = codeObj.toString();

        if (!StrUtil.equals(code, param.getCaptcha())) {
            return ApiResult.fail("验证码错误");
        }
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser user = userService.getUserByUid(uid);
        if(StrUtil.isNotBlank(user.getPhone())){
            return ApiResult.fail("您的账号已经绑定过手机号码");
        }

        user.setPhone(param.getPhone());
        userService.updateById(user);

        return ApiResult.ok("绑定成功");

    }

    @AppLog(value = "小程序绑定手机号", type = 1)
    @PostMapping("/wxapp/binding")
    @ApiOperation(value = "小程序绑定手机号", notes = "小程序绑定手机号")
//    @LcnTransaction
    @GlobalTransactional
    public ApiResult<Map<String,Object>> phone(@Validated @RequestBody WxPhoneParam param) {
        String tenantId= TenantContextHandler.getTenantId();
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser user = userService.getUserByUid(uid);
        if(StrUtil.isNotBlank(user.getPhone())){
            throw new YshopException("您的账号已经绑定过手机号码");
        }

        //读取redis配置
        String appId = redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId));
        String secret = redisUtils.getY(ShopKeyUtils.getWxAppSecret(tenantId));
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(secret)) {
            throw new YshopException("请先配置小程序");
        }
        WxMaService wxMaService = WxMaConfiguration.getWxMaService();
        String phone = "";
        try {
            String sessionKey = redisUtils.get(ShopConstants.YSHOP_MINI_SESSION_KET+ user.getWxProfile().getRoutineOpenid()).toString();
            WxMaPhoneNumberInfo  phoneNoInfo = wxMaService.getUserService()
                    .getPhoneNoInfo(sessionKey, param.getEncryptedData(), param.getIv());
            phone = phoneNoInfo.getPhoneNumber();
            user.setPhone(phone);
            userService.updateById(user);
        } catch (Exception e) {
            e.printStackTrace();
            throw new YshopException("绑定失败");
        }
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("phone",phone);

        return ApiResult.ok(map,"绑定成功");
    }



}
