/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.weixin.biz.listener;


import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.enums.PayTypeEnum;
import co.yixiang.common.core.event.TemplateBean;
import co.yixiang.common.core.event.TemplateListenEnum;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.common.customer.domain.YxStoreCustomer;
import co.yixiang.mall.common.feign.RemoteCustomerService;
import co.yixiang.weixin.biz.service.WeiXinSubscribeService;
import co.yixiang.weixin.biz.service.WeixinPayService;
import co.yixiang.weixin.biz.service.WeixinTemplateService;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;

/**
 * @author hupeng
 * 异步监听模板通知事件
 */
@Slf4j
@Component
public class TemplateMqListener  {

	@Autowired
	private WeixinTemplateService weixinTemplateService;
	@Autowired
	private WeixinPayService weixinPayService;
	@Autowired
	private WeiXinSubscribeService weiXinSubscribeService;

	@Autowired
	private RemoteCustomerService remoteCustomerService;


	//这里接收rabbitmq的条件是参数为Consumer 并且 方法名和supplier方法名相同
	//这里的返回值是一个匿名函数 返回类型是consumer 类型和提供者的类型一致
	//supplier发送的exchange是 weixinNotice-in-0 这里只需要用weixinNotice方法名即可
	@Bean
	public Consumer<TemplateBean> weixinNotice() {
		return templateBean -> {
			if (StringUtils.isBlank(templateBean.getTenantId())) {
				throw new BadRequestException("租户信息不存在");
			}
			TenantContextHandler.setTenant(templateBean.getTenantId());
			log.info("模板事件类型：{}",templateBean.getTemplateType());
			switch (TemplateListenEnum.toType(templateBean.getTemplateType())){
				case TYPE_1:
					weixinTemplateService.paySuccessNotice(templateBean.getOrderId()
							,templateBean.getPrice(),templateBean.getUid());
					weiXinSubscribeService.paySuccessNotice(templateBean.getOrderId()
							,templateBean.getPrice(),templateBean.getUid());
					/**************给客服发送消息**************/
					try {
						ApiResult<List<YxStoreCustomer>> customers = remoteCustomerService.getCustomers();
						if(customers.getData().size()>0){
							customers.getData().forEach(msg -> {
								if (StrUtil.isNotBlank(msg.getOpenId())) {
									weixinTemplateService.paySuccessNoticeToKefu(templateBean.getOrderId()
											, templateBean.getPrice(), msg.getOpenId(),templateBean.getTenantId());
								}
							});
						}
					} catch (Exception e) {
						log.error("消息发送失败:{}", e);
					}
					break;
				case TYPE_2:
					//处理退款与消息
					if(PayTypeEnum.WEIXIN.getValue().equals(templateBean.getPayType())){
						BigDecimal bigDecimal = new BigDecimal("100");
						int payPrice = bigDecimal.multiply(new BigDecimal(templateBean.getPrice())).intValue();
						weixinPayService.refundOrder(templateBean.getOrderId(),payPrice);
					}

					weixinTemplateService.refundSuccessNotice("您的订单退款申请被通过，钱款将很快还至您的支付账户。",templateBean.getOrderId(), templateBean.getPrice(),
							templateBean.getUid(), templateBean.getTime());
					break;
				case TYPE_3:
					weixinTemplateService.deliverySuccessNotice(templateBean.getOrderId(),templateBean.getDeliveryName(),
							templateBean.getDeliveryId(),templateBean.getUid());
					break;
				case TYPE_4:
					weixinTemplateService.rechargeSuccessNotice(templateBean.getTime(),templateBean.getPrice(),
							templateBean.getUid());
					break;

				case TYPE_9:
					weixinTemplateService.refundSuccessNotice("您的订单退款申请已提交,等待审核。",templateBean.getOrderId(), templateBean.getPrice(),
							templateBean.getUid(), templateBean.getTime());
					/**************给客服发送消息**************/
					try {
						ApiResult<List<YxStoreCustomer>> customers = remoteCustomerService.getCustomers();
						if(customers.getData().size()>0){
							customers.getData().forEach(msg -> {
								if (StrUtil.isNotBlank(msg.getOpenId())) {
									weixinTemplateService.refundSuccessNoticeToKefu("尊敬的客服,您有新的退款申请待处理!",templateBean.getOrderId()
											, templateBean.getPrice(), msg.getOpenId(), templateBean.getTime(),templateBean.getTenantId());
								}
							});
						}
					} catch (Exception e) {
						log.error("消息发送失败:{}", e);
					}
					break;
				default:
					//todo
			}
		};
	}
}
