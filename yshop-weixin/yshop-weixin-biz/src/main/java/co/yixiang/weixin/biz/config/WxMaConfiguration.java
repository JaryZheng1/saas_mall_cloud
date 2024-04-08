package co.yixiang.weixin.biz.config;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.message.WxMaMessageHandler;
import cn.binarywang.wx.miniapp.message.WxMaMessageRouter;
import co.yixiang.common.core.constant.SystemConfigConstants;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import com.google.common.collect.Maps;
import me.chanjar.weixin.common.api.WxConsts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Configuration
public class WxMaConfiguration {
    private static Map<String, WxMaService> maServices = Maps.newHashMap();
    private static Map<String, WxMaMessageRouter> routers = Maps.newHashMap();
    private static RedisUtils redisUtils;
    private static WxMaMessageHandler wxMaMessageHandler;

    public static WxMaMessageRouter getRouter(String appid) {
        return routers.get(appid);
    }
    @Autowired
    public WxMaConfiguration(RedisUtils redisUtils) {
        WxMaConfiguration.redisUtils = redisUtils;
    }

    public static WxMaService getWxMaService() {
        String tenantId= TenantContextHandler.getTenantId();
        WxMaService wxMaService = maServices.get(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId));
        //增加一个redis标识
        if(wxMaService == null || redisUtils.get(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId)) == null){
            WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
            config.setMsgDataFormat("JSON");
            config.setAppid(redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId)));
            config.setSecret(redisUtils.getY(ShopKeyUtils.getWxAppSecret(tenantId)));
            config.setToken(redisUtils.getY(ShopKeyUtils.getWechatMaToken(tenantId)));
            config.setAesKey(redisUtils.getY(ShopKeyUtils.getWechatMaEncodingAESKey(tenantId)));
            wxMaService = new WxMaServiceImpl();
            wxMaService.setWxMaConfig(config);
            maServices.put(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId), wxMaService);
            routers.put(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId), newRouter(wxMaService));
            //增加标识
            redisUtils.set(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId),"yshop");

        }
        return wxMaService;
    }
    /**
     * 移除WxMpService
     */
    public static void removeWxMaService(){
        String tenantId= TenantContextHandler.getTenantId();
        redisUtils.del(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId));
        maServices.remove(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId));
        routers.remove(ShopKeyUtils.getYshopWeiXinMaSevice(tenantId));
    }
    private static WxMaMessageRouter newRouter(WxMaService service) {
        final WxMaMessageRouter router = new WxMaMessageRouter(service);
        router
                .rule().handler(wxMaMessageHandler).next()
                .rule().async(false).msgType(WxConsts.XmlMsgType.EVENT).event(SystemConfigConstants.BINDSTATECHANGE).handler(BINDSTATECHANGE_HANDLER).end();
        return router;
    }
    private static final WxMaMessageHandler BINDSTATECHANGE_HANDLER = (wxMessage, context, service, sessionManager) -> {
        wxMessage.getFromUser();
        wxMessage.getContent();
        return null;
    };
}

