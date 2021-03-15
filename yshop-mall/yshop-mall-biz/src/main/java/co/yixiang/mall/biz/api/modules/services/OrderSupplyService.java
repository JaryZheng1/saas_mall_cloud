/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.api.modules.services;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.OrderInfoEnum;
import co.yixiang.common.core.enums.OrderLogEnum;
import co.yixiang.mall.biz.activity.service.YxStoreBargainUserService;
import co.yixiang.mall.biz.activity.service.YxStorePinkService;
import co.yixiang.mall.biz.api.modules.order.param.ComputeOrderParam;
import co.yixiang.mall.biz.order.service.YxStoreOrderCartInfoService;
import co.yixiang.mall.biz.order.service.YxStoreOrderService;
import co.yixiang.mall.common.activity.domain.YxStoreBargainUser;
import co.yixiang.mall.common.cart.vo.YxStoreCartQueryVo;
import co.yixiang.mall.common.order.domain.YxStoreOrder;
import co.yixiang.mall.common.order.domain.YxStoreOrderCartInfo;
import co.yixiang.mall.common.order.dto.ProductAttrDto;
import co.yixiang.mall.common.order.dto.ProductDto;
import co.yixiang.mall.common.order.vo.OrderCartInfoVo;
import co.yixiang.mall.common.order.vo.YxStoreOrderQueryVo;
import co.yixiang.weixin.common.dto.OrderExtendDto;
import co.yixiang.weixin.common.dto.WxPayDto;
import co.yixiang.weixin.common.weixin.feign.RemoteWeixinService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @ClassName 订单提供者服务
 * @Author hupeng <610796224@qq.com>
 * @Date 2020/6/22
 **/
@Slf4j
@Service
@AllArgsConstructor
public class OrderSupplyService {

    private final YxStoreOrderService storeOrderService;
    private final YxStoreBargainUserService storeBargainUserService;
    private final YxStorePinkService storePinkService;
    private final YxStoreOrderCartInfoService orderCartInfoService;
    private final RemoteWeixinService weixinPayService;

    /**
     * 返回订单产品信息
     * @param unique 订单唯一值
     * @return OrderCartInfoVo
     */
    public OrderCartInfoVo getProductOrder(String unique){
        YxStoreOrderCartInfo orderCartInfo = orderCartInfoService.findByUni(unique);

        YxStoreCartQueryVo cartInfo = JSONObject.parseObject(orderCartInfo.getCartInfo(),
                YxStoreCartQueryVo.class);

        ProductDto productDTO = new ProductDto();
        productDTO.setImage(cartInfo.getProductInfo().getImage());
        productDTO.setPrice(cartInfo.getProductInfo().getPrice().doubleValue());
        productDTO.setStoreName(cartInfo.getProductInfo().getStoreName());
        if(ObjectUtil.isNotEmpty(cartInfo.getProductInfo().getAttrInfo())){
            ProductAttrDto productAttrDTO = new ProductAttrDto();
            productAttrDTO.setImage(cartInfo.getProductInfo().getAttrInfo().getImage());
            productAttrDTO.setPrice(cartInfo.getProductInfo().getAttrInfo().getPrice().doubleValue());
            productAttrDTO.setProductId(cartInfo.getProductInfo().getAttrInfo().getProductId());
            productAttrDTO.setSku(cartInfo.getProductInfo().getAttrInfo().getSku());
            productDTO.setAttrInfo(productAttrDTO);
        }


        return OrderCartInfoVo.builder()
                .bargainId(cartInfo.getBargainId())
                .cartNum(cartInfo.getCartNum())
                .combinationId(cartInfo.getCombinationId())
                .orderId(storeOrderService.getById(orderCartInfo.getOid()).getOrderId())
                .seckillId(cartInfo.getSeckillId())
                .productInfo(productDTO)
                .build();
    }

    /**
     * 订单检测
     * @param uid uid
     * @param key 缓存值
     * @param param ComputeOrderParam
     * @return map
     */
    public Map<String,Object> check(Long uid,String key, ComputeOrderParam param){
        Map<String,Object> map = Maps.newHashMap();
        if(StrUtil.isBlank(key)) {
            throw new YshopException("参数错误");
        }
        YxStoreOrderQueryVo storeOrder = storeOrderService.getOrderInfo(key,uid);
        if(ObjectUtil.isNotNull(storeOrder)){

            OrderExtendDto orderExtendDTO = OrderExtendDto.builder()
                    .key(key)
                    .orderId(storeOrder.getOrderId())
                    .build();
            map.put("status", OrderLogEnum.EXTEND_ORDER.getValue());
            map.put("result", orderExtendDTO);
            map.put("msg",OrderLogEnum.EXTEND_ORDER.getDesc());
        }

        // 砍价
        if(StrUtil.isNotBlank(param.getBargainId()) && NumberUtil.isNumber(param.getBargainId())){
            Long bargainId = Long.valueOf(param.getBargainId());
            if(bargainId > 0){
                YxStoreBargainUser storeBargainUser = storeBargainUserService
                        .getBargainUserInfo(bargainId,uid);
                if(storeBargainUser == null) {
                    throw new YshopException("砍价失败");
                }
                if(OrderInfoEnum.BARGAIN_STATUS_3.getValue().equals(storeBargainUser.getStatus())) {
                    throw new YshopException("砍价已支付");
                }
            }

        }
        // 拼团
        if(StrUtil.isNotBlank(param.getPinkId()) && NumberUtil.isNumber(param.getPinkId())){
            Long pinkId = Long.valueOf(param.getPinkId());
            if(pinkId > 0){
                YxStoreOrder yxStoreOrder = storeOrderService.getOrderPink(pinkId,uid);
                if(yxStoreOrder != null){
                    map.put("status",OrderLogEnum.PINK_ORDER_FAIL_1.getValue());
                    OrderExtendDto orderExtendDTO = new OrderExtendDto();
                    orderExtendDTO.setOrderId(yxStoreOrder.getOrderId());
                    map.put("result",orderExtendDTO);
                    map.put("msg",OrderLogEnum.PINK_ORDER_FAIL_1.getDesc());
                }
                if(yxStoreOrder != null && storePinkService.getIsPinkUid(pinkId,uid)){
                    map.put("status",OrderLogEnum.PINK_ORDER_FAIL_2.getValue());
                    OrderExtendDto orderExtendDTO = new OrderExtendDto();
                    orderExtendDTO.setOrderId(yxStoreOrder.getOrderId());
                    map.put("result",orderExtendDTO);
                    map.put("msg",OrderLogEnum.PINK_ORDER_FAIL_2.getDesc());
                }
            }

        }


        return map;
    }

    /**
     * 支付
     * @param map     map
     * @param orderId 订单号
     * @param uid     uid
     * @param payType 支付方式
     * @param from 来源
     * @param orderDTO orderDTO
     * @return map
     */
//    @LcnTransaction
    @GlobalTransactional
    public Map<String, Object> goPay(Map<String, Object> map, String orderId, Long uid, String payType,
                                     String from, OrderExtendDto orderDTO){
        WxPayDto wxPayDto = new WxPayDto();
        wxPayDto.setMap(map);
        wxPayDto.setOrderId(orderId);
        wxPayDto.setUid(uid);
        wxPayDto.setPayType(payType);
        wxPayDto.setFrom(from);
        wxPayDto.setOrderDTO(orderDTO);
        Map<String, Object> map1 = weixinPayService.goPay(wxPayDto);
        return map1;
    }




}
