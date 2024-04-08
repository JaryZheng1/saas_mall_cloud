package co.yixiang.common.core.utils;


import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.constant.SystemConfigConstants;

/**
 * 处理缓存key值的统一入口，方面后面扩展，
 * 例如:多租户就要在每个key后拼接上租户ID，只要统一修改这里就可以了
 */
public class ShopKeyUtils {
    /**
     * 扩展值，默认为空， 把这个值追加到所有key值上
     */
    private static String getExtendValue() {
        String extendValue = "";
        return extendValue;
    }

    //*********************************begin yx_system_config 通用值 *****************************************************

    /**
     * api_url
     */
    public static String getApiUrl(String tenantId) {
        String apiUrl = SystemConfigConstants.API_URL;
        return tenantId + ":" + apiUrl + getExtendValue();
    }

    /**
     * site_url
     */
    public static String getSiteUrl(String tenantId) {
        String siteUrl = SystemConfigConstants.SITE_URL;
        return tenantId + ":" + siteUrl + getExtendValue();
    }

    /**
     * 腾讯mapkey tengxun_map_key
     */
    public static String getTengXunMapKey(String tenantId) {
        String tengxunMapKey = SystemConfigConstants.TENGXUN_MAP_KEY;
        return tenantId + ":" + tengxunMapKey + getExtendValue();
    }

    //*********************************begin yx_system_config 业务字段 *****************************************************

    /**
     * store_self_mention
     */
    public static String getStoreSelfMention() {
        String storeSelfMention = SystemConfigConstants.STORE_SEFL_MENTION;
        return storeSelfMention + getExtendValue();
    }


    //*********************************begin yx_system_config 微信配置相关字段 *****************************************************

    /**
     * 微信公众号service
     */
    public static String getYshopWeiXinMpSevice(String tenantId) {
        String yshopWeiXinMpSevice = ShopConstants.YSHOP_WEIXIN_MP_SERVICE;
        return tenantId + ":" + yshopWeiXinMpSevice + getExtendValue();
    }

    /**
     * 微信公众号id
     */
    public static String getWechatAppId(String tenantId) {
        String wechatAppId = SystemConfigConstants.WECHAT_APPID;
        return tenantId + ":" + wechatAppId + getExtendValue();
    }

    /**
     * 微信公众号secret
     */
    public static String getWechatAppSecret(String tenantId) {
        String wechatAppSecret = SystemConfigConstants.WECHAT_APPSECRET;
        return tenantId + ":" + wechatAppSecret + getExtendValue();
    }

    /**
     * 微信公众号验证token
     */
    public static String getWechatToken(String tenantId) {
        String wechatToken = SystemConfigConstants.WECHAT_TOKEN;
        return tenantId + ":" + wechatToken + getExtendValue();
    }

    /**
     * 微信公众号 EncodingAESKey
     */
    public static String getWechatEncodingAESKey(String tenantId) {
        String wechatEncodingAESKey = SystemConfigConstants.WECHAT_ENCODINGAESKEY;
        return tenantId + ":" + wechatEncodingAESKey + getExtendValue();
    }

    /**
     * 微信支付service
     */
    public static String getYshopWeiXinPayService(String tenantId) {
        String yshopWeiXinPayService = ShopConstants.YSHOP_WEIXIN_PAY_SERVICE;
        return tenantId + ":" + yshopWeiXinPayService + getExtendValue();
    }

    /**
     * 商户号
     */
    public static String getWxPayMchId(String tenantId) {
        String wxPayMchId = SystemConfigConstants.WXPAY_MCHID;
        return tenantId + ":" + wxPayMchId + getExtendValue();
    }

    /**
     * 商户秘钥
     */
    public static String getWxPayMchKey(String tenantId) {
        String wxPayMchKey = SystemConfigConstants.WXPAY_MCHKEY;
        return tenantId + ":" + wxPayMchKey + getExtendValue();
    }

    /**
     * 商户证书路径
     */
    public static String getWxPayKeyPath(String tenantId) {
        String wxPayKeyPath = SystemConfigConstants.WXPAY_KEYPATH;
        return tenantId + ":" + wxPayKeyPath + getExtendValue();
    }

    /**
     * 微信支付小程序service
     */
    public static String getYshopWeiXinMiniPayService(String tenantId) {
        String yshopWeiXinMiniPayService = ShopConstants.YSHOP_WEIXIN_MINI_PAY_SERVICE;
        return tenantId + ":" + yshopWeiXinMiniPayService + getExtendValue();
    }

    /**
     * 微信支付app service
     */
    public static String getYshopWeiXinAppPayService(String tenantId) {
        String yshopWeiXinAppPayService = ShopConstants.YSHOP_WEIXIN_APP_PAY_SERVICE;
        return tenantId + ":" +yshopWeiXinAppPayService + getExtendValue();
    }

    /**
     * 微信小程序id
     */
    public static String getWxAppAppId(String tenantId) {
        String wxAppAppId = SystemConfigConstants.WXAPP_APPID;
        return tenantId + ":" + wxAppAppId + getExtendValue();
    }

    /**
     * 微信小程序秘钥
     */
    public static String getWxAppSecret(String tenantId) {
        String wxAppSecret = SystemConfigConstants.WXAPP_SECRET;
        return tenantId + ":" +wxAppSecret + getExtendValue();
    }

    /**
     * 微信公众号验证token
     */
    public static String getWechatMaToken(String tenantId) {
        String wechatToken = SystemConfigConstants.WECHAT_MA_TOKEN;
        return tenantId + ":" +wechatToken + getExtendValue();
    }

    /**
     * 微信公众号 EncodingAESKey
     */
    public static String getWechatMaEncodingAESKey(String tenantId) {
        String wechatEncodingAESKey = SystemConfigConstants.WECHAT_MA_ENCODINGAESKEY;
        return tenantId + ":" +wechatEncodingAESKey + getExtendValue();
    }

    /**
     * 支付appId
     */
    public static String getWxNativeAppAppId(String tenantId) {
        String wxNativeAppAppId = SystemConfigConstants.WX_NATIVE_APP_APPID;
        return tenantId + ":" +wxNativeAppAppId + getExtendValue();
    }

    /**
     * 微信小程序service
     *
     * @return
     */
    public static String getYshopWeiXinMaSevice(String tenantId) {
        String yshopWeiXinMaSevice = ShopConstants.YSHOP_WEIXIN_MA_SERVICE;
        return tenantId + ":" +yshopWeiXinMaSevice + getExtendValue();
    }

}
