/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.weixin.biz.config;

import co.yixiang.common.core.enums.PayMethodEnum;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 支付配置
 * @author hupeng
 * @date 2020/03/01
 */
@Slf4j
@Configuration
public class WxPayConfiguration {

	private static Map<String, WxPayService> payServices = Maps.newHashMap();

	private static RedisUtils redisUtils;

	@Autowired
	public WxPayConfiguration(RedisUtils redisUtils) {
		WxPayConfiguration.redisUtils = redisUtils;
	}

	/**
	 *  获取WxPayService
	 * @return
	 */
	public static WxPayService getPayService(PayMethodEnum payMethodEnum) {
		String tenantId= TenantContextHandler.getTenantId();
		WxPayService wxPayService = payServices.get(ShopKeyUtils.getYshopWeiXinPayService(tenantId)+payMethodEnum.getValue());
		if(wxPayService == null || redisUtils.get(ShopKeyUtils.getYshopWeiXinPayService(tenantId)) == null) {
			WxPayConfig payConfig = new WxPayConfig();
			switch (payMethodEnum){
				case WECHAT:
					payConfig.setAppId(redisUtils.getY(ShopKeyUtils.getWechatAppId(tenantId)));
					break;
				case WXAPP:
					payConfig.setAppId(redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId)));
					break;
				case APP:
					payConfig.setAppId(redisUtils.getY(ShopKeyUtils.getWxNativeAppAppId(tenantId)));
					break;
			}

			payConfig.setMchId(redisUtils.getY(ShopKeyUtils.getWxPayMchId(tenantId)));
			payConfig.setMchKey(redisUtils.getY(ShopKeyUtils.getWxPayMchKey(tenantId)));
			payConfig.setKeyPath(redisUtils.getY(ShopKeyUtils.getWxPayKeyPath(tenantId)));
			// 可以指定是否使用沙箱环境
			payConfig.setUseSandboxEnv(false);
			wxPayService = new WxPayServiceImpl();
			wxPayService.setConfig(payConfig);
			payServices.put(ShopKeyUtils.getYshopWeiXinPayService(tenantId)+payMethodEnum.getValue(), wxPayService);

			//增加标识
			redisUtils.set(ShopKeyUtils.getYshopWeiXinPayService(tenantId),"yshop");
		}
		return wxPayService;
    }

//	/**
//	 *  获取小程序WxAppPayService
//	 * @return
//	 */
//	public static WxPayService getWxAppPayService() {
//		WxPayService wxPayService = payServices.get(ShopKeyUtils.getYshopWeiXinMiniPayService());
//		if(wxPayService == null || redisUtils.getY(ShopKeyUtils.getYshopWeiXinPayService()) == null) {
//			WxPayConfig payConfig = new WxPayConfig();
//			payConfig.setAppId(redisUtils.getY(ShopKeyUtils.getWxAppAppId()));
//			payConfig.setMchId(redisUtils.getY(ShopKeyUtils.getWxPayMchId()));
//			payConfig.setMchKey(redisUtils.getY(ShopKeyUtils.getWxPayMchKey()));
//			payConfig.setKeyPath(redisUtils.getY(ShopKeyUtils.getWxPayKeyPath()));
//			// 可以指定是否使用沙箱环境
//			payConfig.setUseSandboxEnv(false);
//			wxPayService = new WxPayServiceImpl();
//			wxPayService.setConfig(payConfig);
//			payServices.put(ShopKeyUtils.getYshopWeiXinMiniPayService(), wxPayService);
//
//			//增加标识
//			RedisUtil.set(ShopKeyUtils.getYshopWeiXinPayService(),"yshop");
//		}
//		return wxPayService;
//	}

//	/**
//	 *  获取APPPayService
//	 * @return
//	 */
//	public static WxPayService getAppPayService() {
//		WxPayService wxPayService = payServices.get(ShopKeyUtils.getYshopWeiXinAppPayService());
//		if(wxPayService == null || redisUtils.getY(ShopKeyUtils.getYshopWeiXinPayService()) == null) {
//			WxPayConfig payConfig = new WxPayConfig();
//			payConfig.setAppId(redisUtils.getY(ShopKeyUtils.getWxNativeAppAppId()));
//			payConfig.setMchId(redisUtils.getY(ShopKeyUtils.getWxPayMchId()));
//			payConfig.setMchKey(redisUtils.getY(ShopKeyUtils.getWxPayMchKey()));
//			payConfig.setKeyPath(redisUtils.getY(ShopKeyUtils.getWxPayKeyPath()));
//			// 可以指定是否使用沙箱环境
//			payConfig.setUseSandboxEnv(false);
//			wxPayService = new WxPayServiceImpl();
//			wxPayService.setConfig(payConfig);
//			payServices.put(ShopKeyUtils.getYshopWeiXinAppPayService(), wxPayService);
//
//			//增加标识
//			RedisUtil.set(ShopKeyUtils.getYshopWeiXinPayService(),"yshop");
//		}
//		return wxPayService;
//	}

	/**
	 * 移除WxPayService
	 */
	public static void removeWxPayService(){
		String tenantId= TenantContextHandler.getTenantId();
		redisUtils.del(ShopKeyUtils.getYshopWeiXinPayService(tenantId));
		payServices.remove(ShopKeyUtils.getYshopWeiXinPayService(tenantId));
		//payServices.remove(ShopKeyUtils.getYshopWeiXinMiniPayService());
		//payServices.remove(ShopKeyUtils.getYshopWeiXinAppPayService());
	}

}
