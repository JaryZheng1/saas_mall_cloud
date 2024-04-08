package co.yixiang.weixin.biz.controller;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.bean.WxMaUserInfo;
import co.yixiang.mall.common.oauth.vo.OauthPhone;
import co.yixiang.weixin.common.weixin.vo.LoginParam;
import co.yixiang.weixin.biz.service.WxOauthService;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weixinOauth")
public class WeixinOauthController {

    @Autowired
    private WxOauthService wxOauthService;

    /**
     * 小程序登录
     * @param loginParam
     * @return
     */
    @PostMapping("/wxMaOauth")
    public OauthPhone wxMaOauth(@RequestBody LoginParam loginParam){
        return wxOauthService.wxMaOauthService(loginParam);
    }

    /**
     * 微信公众号授权登录
     * @param code
     * @return
     */
    @GetMapping("/wxMaOauth")
    public WxOAuth2UserInfo wxMpOauth(@RequestParam String code){
        return wxOauthService.wxMpOauthService(code);
    }
}
