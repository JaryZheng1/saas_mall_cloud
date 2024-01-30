package co.yixiang.auth.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.annotation.AnonymousAccess;
import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.SecurityConstants;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.utils.ServletUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.security.service.RedisClientDetailsService;
import co.yixiang.common.security.token.PhoneAuthenticationToken;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.common.feign.RemoteMemberUserService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.param.HLoginParam;
import co.yixiang.mall.common.mall.param.RegParam;
import co.yixiang.mall.common.mall.param.VerityParam;
import co.yixiang.weixin.common.weixin.vo.LoginParam;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.common.exceptions.InvalidGrantException;
import org.springframework.security.oauth2.provider.ClientDetails;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.security.oauth2.provider.OAuth2RequestFactory;
import org.springframework.security.oauth2.provider.TokenRequest;
import org.springframework.security.oauth2.provider.token.AuthorizationServerTokenServices;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 身份信息获取
 *
 * @author yshop
 */
@RestController
@RequestMapping("/oauth")
public class AppAuthController {
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    @Autowired
    private RemoteMemberUserService remoteMemberUserService;
    @Autowired
    private RedisClientDetailsService redisClientDetailsService;
    private final AuthorizationServerTokenServices tokenServices;
    private final AuthenticationManager authenticationManager;
    private final OAuth2RequestFactory oAuth2RequestFactory;
    private final RedisUtils redisUtil;
    public AppAuthController(AuthorizationServerTokenServices tokenServices, AuthenticationManager authenticationManager, OAuth2RequestFactory oAuth2RequestFactory,RedisUtils redisUtil) {
        this.tokenServices = tokenServices;
        this.authenticationManager = authenticationManager;
        this.oAuth2RequestFactory = oAuth2RequestFactory;
        this.redisUtil=redisUtil;
    }

    /**
     * H5登陆
     *
     * @param loginParam
     * @return
     */
    @AnonymousAccess
    @PostMapping(value = "/login")
    public ApiResult<Map<String, Object>> login(@Validated @RequestBody HLoginParam loginParam) {


        //去请求原有的逻辑获取用户信息
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.HLogin(loginParam);

        if (yxUserApiResult.getStatus() != 200) {
            throw new YshopException(yxUserApiResult.getMsg());
        }

        //然后根据移动端用户信息账号密码去手动发起oauth2
        return getMapApiResult(yxUserApiResult,loginParam.getPassword());

    }
    /**
     * H5验证码登录
     *
     * @param regParam
     * @return
     */
    @AnonymousAccess
    @PostMapping(value = "/login/mobile")
    public ApiResult loginMobile(@RequestBody RegParam regParam) {
        String tenantId = TenantContextHandler.getTenantId();
        String account = regParam.getAccount();
        String captcha = regParam.getCaptcha();
        Object codeObj = redisUtil.get(tenantId + ":" + "code_" + account);
        if(codeObj == null){
            return ApiResult.fail("请先获取验证码");
        }
        String code = codeObj.toString();
        if (!StrUtil.equals(code, captcha)) {
            return ApiResult.fail("验证码错误");
        }

        HLoginParam loginParam=new HLoginParam();
        loginParam.setUsername(account);
        //去请求原有的逻辑获取用户信息
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.HLogin(loginParam);

        if (yxUserApiResult.getStatus() != 200) {
            throw new YshopException(yxUserApiResult.getMsg());
        }

        //然后根据移动端用户信息账号和验证码
        return getMapApiCodeResult(yxUserApiResult, account, captcha);

    }

    /**
     * 小程序授权登录
     *
     * @param loginParam
     * @return
     */
    @AnonymousAccess
    @PostMapping(value = "/wxappLogin")
    public ApiResult<Map<String, Object>> wxapp(@Validated @RequestBody LoginParam loginParam, HttpServletRequest request) {


        //去请求原有的逻辑获取用户信息
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.wxappLogin(loginParam);

        //然后根据移动端用户信息账号密码去手动发起oauth2
        return getMapApiResult(yxUserApiResult,ShopConstants.YSHOP_DEFAULT_PWD);

    }

    @PostMapping(value = "/loginAuth")
    public ApiResult<Map<String, Object>> loginAuth(@Validated @RequestBody LoginParam loginParam, HttpServletRequest request) {

        //去请求原有的逻辑获取用户信息
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.loginAuth(loginParam);

        Map<String, Object> map = new LinkedHashMap<>(2);
        //保存在线用户信息
        //remoteMemberUserService.saveLoginOnUser(yxUserApiResult.getData(), auth2AccessToken.getValue());
        map.put("user", yxUserApiResult.getData());
        return ApiResult.ok(map).setMsg("登陆成功");

    }
    @AnonymousAccess
    @PostMapping("/register")
    public ApiResult<String> register(@Validated @RequestBody RegParam param) {
        String tenantId = TenantContextHandler.getTenantId();
        Object codeObj = redisUtil.get(tenantId + ":" + "code_" + param.getAccount());
        if(codeObj == null){
            return ApiResult.fail("请先获取验证码");
        }
        String code = codeObj.toString();
        if (!StrUtil.equals(code, param.getCaptcha())) {
            return ApiResult.fail("验证码错误");
        }
        return remoteMemberUserService.register(param);
    }

    @AnonymousAccess
    @PostMapping("/register/verify")
    public ApiResult<String> verify(@Validated @RequestBody VerityParam param) {
        return remoteMemberUserService.verify(param);
    }


    /**
     * 方法提取
     *
     * @param yxUserApiResult
     * @return
     */
//    @LcnTransaction
    @GlobalTransactional
    private ApiResult<Map<String, Object>> getMapApiResult(ApiResult<YxUser> yxUserApiResult,String password) {
        if (yxUserApiResult.getStatus() != 200) {
            throw new YshopException(yxUserApiResult.getMsg());
        }
        OAuth2AccessToken auth2AccessToken = this.getOauth2AccessToken(yxUserApiResult.getData().getUsername(), password);
        Map<String, Object> map = new LinkedHashMap<>(2);
        //保存在线用户信息
        //remoteMemberUserService.saveLoginOnUser(yxUserApiResult.getData(), auth2AccessToken.getValue());
        map.put("token", auth2AccessToken.getValue());
        map.put("expires_time", DateUtil.formatDateTime(auth2AccessToken.getExpiration()));
        return ApiResult.ok(map).setMsg("登陆成功");
    }

    @GlobalTransactional
    private ApiResult<Map<String, Object>> getMapApiCodeResult(ApiResult<YxUser> yxUserApiResult,String phone,String code) {
        if (yxUserApiResult.getStatus() != 200) {
            throw new YshopException(yxUserApiResult.getMsg());
        }
        OAuth2AccessToken auth2AccessToken = this.getOauth2AccessCodeToken(phone, code);
        Map<String, Object> map = new LinkedHashMap<>(2);
        //保存在线用户信息
        //remoteMemberUserService.saveLoginOnUser(yxUserApiResult.getData(), auth2AccessToken.getValue());
        map.put("token", auth2AccessToken.getValue());
        map.put("expires_time", DateUtil.formatDateTime(auth2AccessToken.getExpiration()));
        return ApiResult.ok(map).setMsg("登陆成功");
    }


    /**
     * 公众号授权登录
     *
     * @param code
     * @param spread
     * @return
     */
    @AnonymousAccess
    @GetMapping(value = "/wechatLogin")
    public ApiResult<Map<String, Object>> wechatLogin(@RequestParam(value = "code") String code,
                                                      @RequestParam(value = "spread") String spread,
                                                      HttpServletRequest request) {

        //去请求原有的逻辑获取用户信息
        ApiResult<YxUser> yxUserApiResult = remoteMemberUserService.authLogin(code, spread);

        //然后根据移动端用户信息账号密码去手动发起oauth2
        return getMapApiResult(yxUserApiResult,ShopConstants.YSHOP_DEFAULT_PWD);

    }

    /**
     * 手动创建token
     *
     * @param username
     * @param password
     * @return
     */
    private OAuth2AccessToken getOauth2AccessToken(String username, String password) {
        final HttpServletRequest httpServletRequest = ServletUtils.getRequest();
        httpServletRequest.setAttribute(SecurityConstants.LOGIN_TYPE, SecurityConstants.APP_LOGIN);
        String loginClientId = "yshop";
        ClientDetails clientDetails = null;
        try {
            clientDetails = redisClientDetailsService.loadClientByClientId(loginClientId);
        } catch (Exception e) {
            throw new YshopException("获取移动端登录可用的Client失败");
        }
        if (clientDetails == null) {
            throw new YshopException("未找到移动端登录可用的Client");
        }
        Map<String, String> requestParameters = new HashMap<>(5);
        requestParameters.put(SecurityConstants.GRANT_TYPE, SecurityConstants.PASSWORD);
        requestParameters.put(USERNAME, username);
        requestParameters.put(PASSWORD, password);

        String grantTypes = String.join(",", clientDetails.getAuthorizedGrantTypes());


        Authentication userAuth = new UsernamePasswordAuthenticationToken(username, password);
        ((AbstractAuthenticationToken) userAuth).setDetails(requestParameters);
        try {
            userAuth = authenticationManager.authenticate(userAuth);
        } catch (AccountStatusException ase) {
            //covers expired, locked, disabled cases (mentioned in section 5.2, draft 31)
            throw new InvalidGrantException(ase.getMessage());
        } catch (BadCredentialsException e) {
            // If the username/password are wrong the spec says we should send 400/invalid grant
            throw new InvalidGrantException(e.getMessage());
        }
        if (userAuth == null || !userAuth.isAuthenticated()) {
            throw new InvalidGrantException("Could not authenticate user: " + username);
        }
        TokenRequest tokenRequest = new TokenRequest(requestParameters, clientDetails.getClientId(),
                clientDetails.getScope(),
                grantTypes);
        OAuth2Request storedOAuth2Request = oAuth2RequestFactory.createOAuth2Request(clientDetails, tokenRequest);
        return tokenServices.createAccessToken(new OAuth2Authentication(storedOAuth2Request, userAuth));
    }

    /**
     * 根据用户名验证码获取token
     *
     * @param username         用户名
     * @param verificationCode 验证码
     * @return {@link OAuth2AccessToken}
     */
    private OAuth2AccessToken getOauth2AccessCodeToken(String username, String verificationCode) {
        final HttpServletRequest httpServletRequest = ServletUtils.getRequest();
        httpServletRequest.setAttribute(SecurityConstants.LOGIN_TYPE, SecurityConstants.APP_LOGIN);
        String loginClientId = "yshop";
        ClientDetails clientDetails = null;
        try {
            clientDetails = redisClientDetailsService.loadClientByClientId(loginClientId);
        } catch (Exception e) {
            throw new YshopException("获取移动端登录可用的Client失败");
        }
        if (clientDetails == null) {
            throw new YshopException("未找到移动端登录可用的Client");
        }
        Map<String, String> requestParameters = new HashMap<>(5);
        requestParameters.put(SecurityConstants.GRANT_TYPE, SecurityConstants.CODE);

        requestParameters.put("verificationCode", verificationCode);

        String grantTypes = String.join(",", clientDetails.getAuthorizedGrantTypes());

        Authentication userAuth = new PhoneAuthenticationToken(username, verificationCode);
        ((AbstractAuthenticationToken) userAuth).setDetails(requestParameters);
        try {
            userAuth = authenticationManager.authenticate(userAuth);
        } catch (AccountStatusException ase) {
            //covers expired, locked, disabled cases (mentioned in section 5.2, draft 31)
            throw new InvalidGrantException(ase.getMessage());
        } catch (BadCredentialsException e) {
            // If the username/password are wrong the spec says we should send 400/invalid grant
            throw new InvalidGrantException(e.getMessage());
        }
        if (userAuth == null || !userAuth.isAuthenticated()) {
            throw new InvalidGrantException("Could not authenticate user: " + username);
        }
        TokenRequest tokenRequest = new TokenRequest(requestParameters, clientDetails.getClientId(),
                clientDetails.getScope(),
                grantTypes);
        OAuth2Request storedOAuth2Request = oAuth2RequestFactory.createOAuth2Request(clientDetails, tokenRequest);
        return tokenServices.createAccessToken(new OAuth2Authentication(storedOAuth2Request, userAuth));
    }

}
