/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.weixin.biz.service;

import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.enums.ShopCommonEnum;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.dto.WechatUserDto;
import co.yixiang.mall.common.feign.RemoteMemberUserService;
import co.yixiang.weixin.biz.config.WxMpConfiguration;
import co.yixiang.weixin.common.domain.YxWechatTemplate;
import co.yixiang.weixin.common.enums.WechatTempateEnum;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static co.yixiang.common.core.config.datasource.DynamicDataSourceContextHolder.log;

/**
 * @ClassName 微信公众号模板通知
 * @Author hupeng <610796224@qq.com>
 * @Date 2020/6/27
 **/
@Service
public class WeixinTemplateService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private YxWechatTemplateService yxWechatTemplateService;

    @Autowired
    private RemoteMemberUserService userService;


    /**
     * 充值成功通知
     * @param time 时间
     * @param price 金额
     * @param uid uid
     */
    public void rechargeSuccessNotice(String time,String price,Long uid){
        String openid = this.getUserOpenid(uid);

        if(StrUtil.isBlank(openid)) {
            return;
        }

        Map<String,String> map = new HashMap<>();
        map.put("first","您的账户金币发生变动，详情如下：");
        map.put("keyword1","充值");
        map.put("keyword2",time);
        map.put("keyword3",price);
        map.put("remark", ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.RECHARGE_SUCCESS.getValue());
        if(StrUtil.isNotBlank(tempId)) {
            this.sendWxMpTemplateMessage( openid, tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/user/account",map);
        }
    }


    /**
     * 支付成功通知
     * @param orderId 订单号
     * @param price 金额
     * @param uid uid
     */
    public void paySuccessNotice(String orderId,String price,Long uid){

        String openid = this.getUserOpenid(uid);

        if(StrUtil.isBlank(openid)) {
            return;
        }

        Map<String,String> map = new HashMap<>();
        map.put("first","您的订单已支付成功，我们会尽快为您发货。");
        //订单号
        map.put("keyword1",orderId);
        map.put("keyword2",price);
        map.put("remark",ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.PAY_SUCCESS.getValue());
        if(StrUtil.isNotBlank(tempId)) {
            this.sendWxMpTemplateMessage( openid,tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/order/detail/"+orderId,map);
        }
    }

    /**
     * 退款成功通知
     * @param orderId 订单号
     * @param price 金额
     * @param uid uid
     * @param time 时间
     */
    public void refundSuccessNotice(String title,String orderId,String price,Long uid,String time){

        String openid = this.getUserOpenid(uid);

        if(StrUtil.isBlank(openid)) {
            return;
        }

        Map<String,String> map = new HashMap<>();
        map.put("first",title);
        //订单号
        map.put("keyword1",orderId);
        map.put("keyword2",price);
        map.put("keyword3", time);
        map.put("remark",ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.REFUND_SUCCESS.getValue());
        if(StrUtil.isNotBlank(tempId)) {
            this.sendWxMpTemplateMessage( openid,tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/order/detail/"+orderId,map);
        }
    }

    /**
     * 发送退款申请给客服
     * @param orderId 订单号
     * @param price 金额
     * @param openId openId
     * @param time 时间
     */
    public void refundSuccessNoticeToKefu(String title,String orderId,String price,String openId,String time,String tenantId){

        Map<String,String> map = new HashMap<>();
        map.put("first",title);
        //订单号
        map.put("keyword1",orderId);
        map.put("keyword2",price);
        map.put("keyword3", time);
        map.put("remark",ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.REFUND_SUCCESS.getValue());
        String appId=redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId));
        if(StrUtil.isNotBlank(tempId)) {
            if(StrUtil.isBlank(appId)){
                this.sendWxMpTemplateMessage( openId,tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/order/detail/"+orderId,map);
            }else{
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId)));
                miniProgram.setPagePath("pages/orderAdmin/AdminOrder/index?oid=" + orderId);
                this.sendWxMpTemplateMessageToWx(openId, tempId, miniProgram, map);
            }
        }
    }

    /**
     * 发货成功通知
     * @param orderId 单号
     * @param deliveryName 快递公司
     * @param deliveryId 快递单号
     * @param uid uid
     */
    public void deliverySuccessNotice(String orderId,String deliveryName,
                                      String deliveryId,Long uid){

        String openid = this.getUserOpenid(uid);

        if(StrUtil.isEmpty(openid)) {
            return;
        }

        Map<String,String> map = new HashMap<>();
        map.put("first","亲，宝贝已经启程了，好想快点来到你身边。");
        map.put("keyword2",deliveryName);
        map.put("keyword1",orderId);
        map.put("keyword3",deliveryId);
        map.put("remark",ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.DELIVERY_SUCCESS.getValue());
        if(StrUtil.isNotBlank(tempId)) {
            this.sendWxMpTemplateMessage( openid,tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/order/detail/"+orderId,map);
        }
    }

    /**
     * 支付成功通知给客服
     *
     * @param orderId
     * @param price
     * @param openId
     */
    public void paySuccessNoticeToKefu(String orderId,String price,String openId,String tenantId) {
        Map<String, String> map = new HashMap<>();
        map.put("first", "尊敬的客服,您有新订单了");
        map.put("keyword1",orderId);
        map.put("keyword2",price);
        map.put("remark",ShopConstants.YSHOP_WECHAT_PUSH_REMARK);
        String tempId = this.getTempId(WechatTempateEnum.PAY_SUCCESS.getValue());
        String appId=redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId));
        if(StrUtil.isNotBlank(tempId)) {
            if(StrUtil.isBlank(appId)){
                this.sendWxMpTemplateMessage( openId,tempId, this.getSiteUrl(TenantContextHandler.getTenantId())+"/order/detail/"+orderId,map);
            }else{
                WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
                miniProgram.setAppid(redisUtils.getY(ShopKeyUtils.getWxAppAppId(tenantId)));
                miniProgram.setPagePath("pages/orderAdmin/AdminOrder/index?oid=" + orderId);
                this.sendWxMpTemplateMessageToWx(openId, tempId, miniProgram, map);
            }
        }



    }


    /**
     * 构建微信模板通知
     * @param openId 单号
     * @param templateId 模板id
     * @param url 跳转url
     * @param map map内容
     * @return String
     */
    private String sendWxMpTemplateMessage(String openId, String templateId, String url, Map<String,String> map){
        WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
                .toUser(openId)
                .templateId(templateId)
                .url(url)
                .build();
        map.forEach( (k,v)-> { templateMessage.addData(new WxMpTemplateData(k, v, "#000000"));} );
        String msgId = null;
        WxMpService wxService = WxMpConfiguration.getWxMpService();
        try {
            msgId =   wxService.getTemplateMsgService().sendTemplateMsg(templateMessage);
        } catch (WxErrorException e) {
            e.printStackTrace();
        }
        return msgId;
    }


    public String sendWxMpTemplateMessageToWx(String openId, String templateId, WxMpTemplateMessage.MiniProgram miniProgram, Map<String, String> map) {
        WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
                .toUser(openId)
                .templateId(templateId)
                .miniProgram(miniProgram)
                .build();
        map.forEach((k, v) -> {
            templateMessage.addData(new WxMpTemplateData(k, v, "#000000"));
        });
        String msgId = null;
        WxMpService wxService = WxMpConfiguration.getWxMpService();
        try {
            msgId = wxService.getTemplateMsgService().sendTemplateMsg(templateMessage);
        } catch (WxErrorException e) {
            log.error(e.getMessage(), e);
        }
        return msgId;
    }
    /**
     * 获取模板消息id
     * @param key 模板key
     * @return string
     */
    private String getTempId(String key){
        YxWechatTemplate yxWechatTemplate = yxWechatTemplateService.lambdaQuery()
                .eq(YxWechatTemplate::getType,"template")
                .eq(YxWechatTemplate::getTempkey,key)
                .one();
        if (yxWechatTemplate == null) {
            throw new YshopException("请后台配置key:" + key + "模板消息id");
        }

        if(ShopCommonEnum.IS_STATUS_0.getValue().equals(yxWechatTemplate.getStatus())){
            return "";
        }

        return yxWechatTemplate.getTempid();
    }

    /**
     * 返回H5 url
     * @return url
     */
    private String getSiteUrl(String tenantId){
        String apiUrl = redisUtils.getY(ShopKeyUtils.getSiteUrl(tenantId));
        if(StrUtil.isBlank(apiUrl)){
            return "";
        }
        return apiUrl;
    }

    /**
     * 获取openid
     * @param uid uid
     * @return String
     */
    private String getUserOpenid(Long uid){
        YxUser yxUser = userService.getUserByUid(uid);
        if(yxUser == null) {
            return "";
        }

        WechatUserDto wechatUserDto = yxUser.getWxProfile();
        if(wechatUserDto == null) {
            return "";
        }
        if(StrUtil.isBlank(wechatUserDto.getOpenid())) {
            return "";
        }
        return wechatUserDto.getOpenid();

    }


}
