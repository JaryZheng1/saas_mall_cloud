/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.weixin.biz.service;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.api.BusinessException;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.*;
import co.yixiang.common.core.utils.RequestHolder;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.common.feign.RemoteMemberUserService;
import co.yixiang.mall.common.feign.RemoteOrderService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.domain.YxUserRecharge;
import co.yixiang.mall.common.mall.dto.WechatUserDto;
import co.yixiang.mall.common.order.vo.YxStoreOrderQueryVo;
import co.yixiang.weixin.biz.config.WxPayConfiguration;
import co.yixiang.weixin.common.dto.OrderExtendDto;
import com.github.binarywang.wxpay.bean.entpay.EntPayRequest;
import com.github.binarywang.wxpay.bean.order.WxPayAppOrderResult;
import com.github.binarywang.wxpay.bean.order.WxPayMpOrderResult;
import com.github.binarywang.wxpay.bean.order.WxPayMwebOrderResult;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName 微信支付WeixinPayService
 * @Author hupeng <610796224@qq.com>
 * @Date 2020/6/27
 **/
@Service
@Slf4j
public class WeixinPayService {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RemoteMemberUserService userService;
    @Autowired
    private RemoteOrderService storeOrderService;

    /**
     * 统一支付入口
     * @param orderId 单号
     * @param from 来源
     * @param attach 备注 普通支付还是充值
     * @param body 内容
     * @return Object
     */
    public Object unifyPay(String orderId, String from, String attach, String body) {
        long uid = 0;
        int payPrice = 0;
        BigDecimal bigDecimal = new BigDecimal(100);
        //普通支付
        if(BillDetailEnum.TYPE_3.getValue().equals(attach)){
            ApiResult<YxStoreOrderQueryVo> yxStoreOrderQueryVoApiResult = storeOrderService.orderDetail(orderId);
            YxStoreOrderQueryVo orderInfo = yxStoreOrderQueryVoApiResult.getData();
            if(ObjectUtil.isNull(orderInfo)) {
                throw new YshopException("订单不存在");
            }
            if(orderInfo.getPaid().equals(OrderInfoEnum.PAY_STATUS_1.getValue())) {
                throw new YshopException("该订单已支付");
            }

            if(orderInfo.getPayPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new YshopException("该支付无需支付");
            }

            uid = orderInfo.getUid().intValue();
            //计算分
            payPrice = bigDecimal.multiply(orderInfo.getPayPrice()).intValue();
        }else{ //充值
            YxUserRecharge userRecharge = storeOrderService.getOneByOrderId(orderId);
            if(userRecharge == null) {
                throw new BusinessException("充值订单不存在");
            }

            if(userRecharge.getPaid().equals(OrderInfoEnum.PAY_STATUS_1.getValue())) {
                throw new YshopException("该订单已支付");
            }
            uid = userRecharge.getUid();
            payPrice = bigDecimal.multiply(userRecharge.getPrice()).intValue();
        }


        YxUser yxUser = userService.getUserByUid(uid);
        if(yxUser == null) {
            throw new YshopException("用户错误");
        }


        WechatUserDto wechatUserDto = yxUser.getWxProfile();

        WxPayService wxPayService = null;
        if(AppFromEnum.ROUNTINE.getValue().equals(from)){
            wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.WXAPP);
        }else if(AppFromEnum.APP.getValue().equals(from)){
            wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.APP);
        }else{
            wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.WECHAT);
        }
        WxPayUnifiedOrderRequest orderRequest = new WxPayUnifiedOrderRequest();
        orderRequest.setOutTradeNo(orderId);
        orderRequest.setTotalFee(payPrice);
        orderRequest.setSpbillCreateIp(RequestHolder.getClientIP());
        orderRequest.setNotifyUrl(this.getApiUrl(TenantContextHandler.getTenantId()) + "/weixin/wechat/notify/"+ TenantContextHandler.getTenantId());
        orderRequest.setBody(body);
        orderRequest.setAttach(attach);

        if (AppFromEnum.WEIXIN_H5.getValue().equals(from)) {
            orderRequest.setTradeType("MWEB");
        } else if (AppFromEnum.APP.getValue().equals(from)) {
            orderRequest.setTradeType("APP");
        } else if (AppFromEnum.PC.getValue().equals(from)) {
            orderRequest.setTradeType("NATIVE");
            orderRequest.setProductId(UUID.fastUUID().toString());
        } else {
            orderRequest.setTradeType("JSAPI");
            if (AppFromEnum.ROUNTINE.getValue().equals(from)) {
                orderRequest.setOpenid(wechatUserDto.getRoutineOpenid());
            } else {
                orderRequest.setOpenid(wechatUserDto.getOpenid());
            }
        }
        try {
            return wxPayService.createOrder(orderRequest);
        }catch (WxPayException e) {
            log.info("支付错误信息：{}",e.getMessage());
            throw new BusinessException(e.getMessage());
        }


    }




    /**
     * 退款
     * @param orderId orderId
     * @param refundFee refundFee 单位分
     */
    public void refundOrder(String orderId, Integer refundFee) {

        ApiResult<YxStoreOrderQueryVo> yxStoreOrderQueryVoApiResult = storeOrderService.orderDetail(orderId);
        YxStoreOrderQueryVo orderInfo = yxStoreOrderQueryVoApiResult.getData();
        if(PayTypeEnum.YUE.getValue().equals(orderInfo.getPayType())) {
            return;
        }
        if(orderInfo.getExtendOrderId()!=null){
            orderId=orderInfo.getExtendOrderId();
        }
        WxPayService wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.WECHAT);
        if (StrUtil.isEmpty(wxPayService.getConfig().getAppId())) {
            wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.WXAPP);
        }
        WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();
        BigDecimal bigDecimal = new BigDecimal("100");
        int totalFee = bigDecimal.multiply(orderInfo.getPayPrice()).intValue();
        //订单总金额
        wxPayRefundRequest.setTotalFee(totalFee);
        wxPayRefundRequest.setOutTradeNo(orderId);
        //生成退款单号
        String orderSn = IdUtil.getSnowflake(0,0).nextIdStr();
        wxPayRefundRequest.setOutRefundNo(orderSn);
        //退款金额
        wxPayRefundRequest.setRefundFee(refundFee);
        wxPayRefundRequest.setNotifyUrl(this.getApiUrl(TenantContextHandler.getTenantId()) + "/weixin/notify/refund/"+TenantContextHandler.getTenantId());

        try {
            wxPayService.refundV2(wxPayRefundRequest);
        } catch (WxPayException e) {
            log.info("退款错误信息：{}",e.getMessage());
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 企业打款
     * @param openid 微信openid
     * @param no 单号
     * @param userName 用户姓名
     * @param amount 金额
     * @throws WxPayException
     */
    public void entPay(String openid,String no,String userName,Integer amount) throws WxPayException {
        WxPayService wxPayService = WxPayConfiguration.getPayService(PayMethodEnum.WECHAT);
        EntPayRequest entPayRequest = new EntPayRequest();

        entPayRequest.setOpenid(openid);
        entPayRequest.setPartnerTradeNo(no);
        entPayRequest.setCheckName("FORCE_CHECK");
        entPayRequest.setReUserName(userName);
        entPayRequest.setAmount(amount);
        entPayRequest.setDescription("提现");
        entPayRequest.setSpbillCreateIp(RequestHolder.getClientIP());
        wxPayService.getEntPayService().entPay(entPayRequest);

    }

//    @LcnTransaction
    @GlobalTransactional
    public Map<String, Object> goPay(Map<String, Object> map, String orderId, Long uid, String payType,
                                     String from, OrderExtendDto orderDTO){
        switch (PayTypeEnum.toType(payType)){
            case WEIXIN:
                Map<String,String> jsConfig = new HashMap<>();
                if(AppFromEnum.WEIXIN_H5.getValue().equals(from)){
                    WxPayMwebOrderResult wxPayMwebOrderResult = (WxPayMwebOrderResult)this
                            .unifyPay(orderId,from, BillDetailEnum.TYPE_3.getValue(),"H5商品购买");

                    log.info("wxPayMwebOrderResult:{}",wxPayMwebOrderResult);
                    jsConfig.put("mweb_url",wxPayMwebOrderResult.getMwebUrl());
                    orderDTO.setJsConfig(jsConfig);
                    map.put("result",orderDTO);
                    map.put("status","WECHAT_H5_PAY");
                    map.put("payMsg","订单创建成功");
                    return map;
                } else if(AppFromEnum.ROUNTINE.getValue().equals(from)){
                    map.put("status","WECHAT_PAY");
                    WxPayMpOrderResult wxPayMpOrderResult = (WxPayMpOrderResult)this
                            .unifyPay(orderId,from, BillDetailEnum.TYPE_3.getValue(),"小程序商品购买");
                    jsConfig.put("appId",wxPayMpOrderResult.getAppId());
                    jsConfig.put("timeStamp",wxPayMpOrderResult.getTimeStamp());
                    jsConfig.put("paySign",wxPayMpOrderResult.getPaySign());
                    jsConfig.put("nonceStr",wxPayMpOrderResult.getNonceStr());
                    jsConfig.put("package",wxPayMpOrderResult.getPackageValue());
                    jsConfig.put("signType",wxPayMpOrderResult.getSignType());
                    orderDTO.setJsConfig(jsConfig);
                    map.put("payMsg","订单创建成功");
                    map.put("result",orderDTO);
                    return map;
                }else if(AppFromEnum.APP.getValue().equals(from)){//app支付
                    map.put("status","WECHAT_APP_PAY");
                    WxPayAppOrderResult wxPayAppOrderResult = (WxPayAppOrderResult)this
                            .unifyPay(orderId,from, BillDetailEnum.TYPE_3.getValue(),"APP商品购买");
                    jsConfig.put("appid",wxPayAppOrderResult.getAppId());
                    jsConfig.put("partnerid",wxPayAppOrderResult.getPartnerId());
                    jsConfig.put("prepayid",wxPayAppOrderResult.getPrepayId());
                    jsConfig.put("package",wxPayAppOrderResult.getPackageValue());
                    jsConfig.put("noncestr",wxPayAppOrderResult.getNonceStr());
                    jsConfig.put("timestamp",wxPayAppOrderResult.getTimeStamp());
                    jsConfig.put("sign",wxPayAppOrderResult.getSign());
                    orderDTO.setJsConfig(jsConfig);
                    map.put("result",orderDTO);
                    map.put("payMsg","订单创建成功");
                    return map;
                }else{//公众号
                    map.put("status","WECHAT_PAY");
                    WxPayMpOrderResult wxPayMpOrderResult = (WxPayMpOrderResult)this
                            .unifyPay(orderId,from, BillDetailEnum.TYPE_3.getValue(),"公众号商品购买");

                    log.info("WxPayMpOrderResult:{}",wxPayMpOrderResult);

                    jsConfig.put("appId",wxPayMpOrderResult.getAppId());
                    jsConfig.put("timestamp",wxPayMpOrderResult.getTimeStamp());
                    jsConfig.put("nonceStr",wxPayMpOrderResult.getNonceStr());
                    jsConfig.put("package",wxPayMpOrderResult.getPackageValue());
                    jsConfig.put("signType",wxPayMpOrderResult.getSignType());
                    jsConfig.put("paySign",wxPayMpOrderResult.getPaySign());
                    orderDTO.setJsConfig(jsConfig);
                    map.put("result",orderDTO);
                    map.put("payMsg","订单创建成功");

                    return map;
                }
            case YUE:
                storeOrderService.yuePay(orderId,uid);
                map.put("payMsg","余额支付成功");
                return map;
            case INTEGRAL:
                storeOrderService.integralPay(orderId,uid);
                map.put("payMsg","积分兑换成功");
                return map;
            default:

        }

        map.put("payMsg","订单生成失败");
        return map;
    }
    /**
     * 返回H5 url
     * @return url
     */
    private String getApiUrl(String tenantId){
        String apiUrl = redisUtils.getY(ShopKeyUtils.getApiUrl(tenantId));
        if(StrUtil.isBlank(apiUrl)){
            throw new YshopException("请配置移动端api地址");
        }
        return apiUrl;
    }


}
