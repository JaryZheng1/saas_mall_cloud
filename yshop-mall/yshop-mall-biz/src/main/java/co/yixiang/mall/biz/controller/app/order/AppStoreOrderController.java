/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.controller.app.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.annotation.AnonymousAccess;
import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.OrderInfoEnum;
import co.yixiang.common.core.enums.OrderLogEnum;
import co.yixiang.common.core.enums.PayTypeEnum;
import co.yixiang.common.core.enums.ShipperCodeEnum;
import co.yixiang.common.log.annotation.AppLog;
import co.yixiang.common.security.utils.SecurityUtils;
import co.yixiang.mall.biz.service.app.services.CreatShareProductService;
import co.yixiang.mall.biz.service.app.services.OrderSupplyService;
import co.yixiang.mall.biz.service.admin.order.service.YxStoreOrderService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserService;
import co.yixiang.mall.common.app.order.param.ComputeOrderParam;
import co.yixiang.mall.common.app.order.param.ConfirmOrderParam;
import co.yixiang.mall.common.app.order.param.DoOrderParam;
import co.yixiang.mall.common.app.order.param.ExpressParam;
import co.yixiang.mall.common.app.order.param.HandleOrderParam;
import co.yixiang.mall.common.app.order.param.OrderVerifyParam;
import co.yixiang.mall.common.app.order.param.PayParam;
import co.yixiang.mall.common.app.order.param.ProductOrderParam;
import co.yixiang.mall.common.app.order.param.ProductReplyParam;
import co.yixiang.mall.common.app.order.param.RefundParam;
import co.yixiang.mall.common.express.ExpressService;
import co.yixiang.mall.common.express.config.ExpressAutoConfiguration;
import co.yixiang.mall.common.express.dao.ExpressInfo;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.order.domain.YxStoreOrder;
import co.yixiang.mall.common.order.dto.YxStoreOrderDto;
import co.yixiang.mall.common.order.param.OrderParam;
import co.yixiang.mall.common.order.vo.ComputeVo;
import co.yixiang.mall.common.order.vo.ConfirmOrderVo;
import co.yixiang.mall.common.order.vo.OrderCartInfoVo;
import co.yixiang.mall.common.order.vo.YxStoreOrderQueryVo;
import co.yixiang.weixin.common.dto.OrderExtendDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单控制器
 * </p>
 *
 * @author hupeng
 * @since 2019-10-27
 */
@Slf4j
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Api(value = "订单模块", tags = "商城:订单模块", description = "订单模块")
public class AppStoreOrderController {

    private final YxStoreOrderService storeOrderService;
    private final OrderSupplyService orderSupplyService;
    private final CreatShareProductService creatShareProductService;
    private final YxUserService yxUserService;

    @Value("${file.path}")
    private String path;


    /**
     * 订单确认
     */
    @AppLog(value = "订单确认", type = 1)
    @PostMapping("/order/confirm")
    @ApiOperation(value = "订单确认",notes = "订单确认")
    public ApiResult<ConfirmOrderVo> confirm(@Validated @RequestBody ConfirmOrderParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        return ApiResult.ok(storeOrderService.confirmOrder(yxUser,param.getCartId()));

    }

    /**
     * 计算订单金额
     */

    @PostMapping("/order/computed/{key}")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "唯一的key", paramType = "query", dataType = "string")
    })
    @ApiOperation(value = "计算订单金额",notes = "计算订单金额")
    public ApiResult<Map<String,Object>> computedOrder(@Validated @RequestBody ComputeOrderParam param,
                                                       @PathVariable String key){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        Map<String,Object> map = orderSupplyService.check(yxUser.getUid(),key,param);
        if(OrderLogEnum.EXTEND_ORDER.getValue().equals(map.get("status"))
                || OrderLogEnum.PINK_ORDER_FAIL_1.getValue().equals(map.get("status"))
                || OrderLogEnum.PINK_ORDER_FAIL_2.getValue().equals(map.get("status")) ){
            return ApiResult.ok(map,map.get("msg").toString());
        }

        ComputeVo computeVo = storeOrderService.computedOrder(yxUser,key,
                param.getCouponId(),
                param.getUseIntegral(),
                param.getShippingType(),
                param.getAddressId());

        map.put("result",computeVo);
        map.put("status",OrderLogEnum.NONE_ORDER.getValue());
        return ApiResult.ok(map);
    }

    /**
     * 订单创建
     */
    @AppLog(value = "订单创建", type = 1)
    @PostMapping("/order/create/{key}")
    @ApiOperation(value = "订单创建",notes = "订单创建")
    public ApiResult<Map<String,Object>> create(@Valid @RequestBody OrderParam param,
                                             @PathVariable String key){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        ComputeOrderParam computeOrderParam = new ComputeOrderParam();
        BeanUtil.copyProperties(param,computeOrderParam);
        Map<String,Object> map = orderSupplyService.check(yxUser.getUid(),key,computeOrderParam);
        if(OrderLogEnum.EXTEND_ORDER.getValue().equals(map.get("status"))
                || OrderLogEnum.PINK_ORDER_FAIL_2.getValue().equals(map.get("status"))
                || OrderLogEnum.PINK_ORDER_FAIL_1.getValue().equals(map.get("status")) ){
            return ApiResult.ok(map,map.get("msg").toString());
        }


        //创建订单
        YxStoreOrder order = storeOrderService.createOrder(yxUser,key,param);

        if(ObjectUtil.isNull(order)) {
            throw new YshopException("订单生成失败");
        }

        String orderId = order.getOrderId();

        OrderExtendDto orderDTO = new OrderExtendDto();
        orderDTO.setKey(key);
        orderDTO.setOrderId(orderId);
        map.put("status",OrderLogEnum.CREATE_ORDER_SUCCESS.getValue());
        map.put("result",orderDTO);

        //开始处理支付
        //处理金额为0的情况
        if(order.getPayPrice().compareTo(BigDecimal.ZERO) <= 0 && !param.getPayType().equals(PayTypeEnum.INTEGRAL.getValue())){
            storeOrderService.yuePay(orderId,yxUser.getUid());
            map.put("payMsg","支付成功");
            return ApiResult.ok(map,"支付成功");
        }

        Map<String, Object> goPay = orderSupplyService.goPay(map, orderId, yxUser.getUid(),
                param.getPayType(), param.getFrom(), orderDTO);

        return ApiResult.ok(goPay,goPay.get("payMsg").toString());
    }


    /**
     *  订单支付
     */
    @AppLog(value = "订单支付", type = 1)
    @PostMapping("/order/pay")
    @ApiOperation(value = "订单支付",notes = "订单支付")
    public ApiResult<Map<String,Object>> pay(@Valid @RequestBody PayParam param){
        Map<String,Object> map = new LinkedHashMap<>();
        Long uid = SecurityUtils.getLoginUser().getId();
        YxStoreOrderQueryVo storeOrder = storeOrderService
                .getOrderInfo(param.getUni(),uid);
        if(ObjectUtil.isNull(storeOrder)) {
            throw new YshopException("订单不存在");
        }

        if(OrderInfoEnum.REFUND_STATUS_1.getValue().equals(storeOrder.getPaid())) {
            throw new YshopException("该订单已支付");
        }

        String orderId = storeOrder.getOrderId();

        OrderExtendDto orderDTO = new OrderExtendDto();
        orderDTO.setOrderId(orderId);
        map.put("status","SUCCESS");
        map.put("result",orderDTO);


        if(storeOrder.getPayPrice().compareTo(BigDecimal.ZERO) <= 0&&!param.getPaytype().equals(PayTypeEnum.INTEGRAL.getValue())){
            storeOrderService.yuePay(orderId,uid);
            return ApiResult.ok(map,"支付成功");
        }

        //处理是否已经修改过订单价格，如果修改用新的单号去拉起支付
        if(StrUtil.isNotBlank(storeOrder.getExtendOrderId())) {
            orderId = storeOrder.getExtendOrderId();
        }


        Map<String, Object> goPay= orderSupplyService.goPay(map,orderId,uid, param.getPaytype(),param.getFrom(),orderDTO);

        return ApiResult.ok(goPay);
    }

    /**
     * 余额支付远程调用接口
     */
    @GetMapping("/order/yuePay")
    public void yuePay(@RequestParam String orderId, @RequestParam Long uid){
        storeOrderService.yuePay(orderId,uid);
     }


    /**
     * 支付成功后操作远程调用接口
     * @param orderId 订单号
     * @param payType 支付方式
     */
    @GetMapping("/order/paySuccess")
    public void paySuccess(@RequestParam String orderId,@RequestParam String payType){
        storeOrderService.paySuccess(orderId,payType);
    }
    /**
     * 订单列表
     */
    @AppLog(value = "查看订单列表", type = 1)
    @GetMapping("/order/list")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "商品状态,默认为0未支付 1待发货 2待收货 3待评价 4已完成 5退款中 6已退款 7退款", paramType = "query", dataType = "int"),
            @ApiImplicitParam(name = "page", value = "页码,默认为1", paramType = "query", dataType = "int"),
            @ApiImplicitParam(name = "limit", value = "页大小,默认为10", paramType = "query", dataType = "int")
    })
    @ApiOperation(value = "订单列表",notes = "订单列表")
    public ApiResult<List<YxStoreOrderQueryVo>> orderList(@RequestParam(value = "type",defaultValue = "0") int type,
                                                          @RequestParam(value = "page",defaultValue = "1") int page,
                                                          @RequestParam(value = "limit",defaultValue = "10") int limit){
        Long uid = SecurityUtils.getLoginUser().getId();
        return ApiResult.ok(storeOrderService.orderList(uid,type, page,limit));
    }


    /**
     * 订单详情
     */
    @AppLog(value = "查看订单详情", type = 1)
    @GetMapping("/order/detail/{key}")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "唯一的key", paramType = "query", dataType = "string")
    })
    @ApiOperation(value = "订单详情",notes = "订单详情")
    public ApiResult<YxStoreOrderQueryVo> detail(@PathVariable String key){
        Long uid = SecurityUtils.getLoginUser().getId();
        if(StrUtil.isEmpty(key)) {
            throw new YshopException("参数错误");
        }
        YxStoreOrderQueryVo storeOrder = storeOrderService.getOrderInfo(key,uid);
        if(ObjectUtil.isNull(storeOrder)){
            throw new YshopException("订单不存在");
        }
        storeOrder = creatShareProductService.handleQrcode(storeOrder,path);

        return ApiResult.ok(storeOrderService.handleOrder(storeOrder));
    }

    /**
     * 修改订单远程调用
     * @param storeOrder
     */
    @AnonymousAccess
    @PostMapping("/order/updateById")
    public void updateById(@RequestBody YxStoreOrder storeOrder){
        storeOrderService.updateById(storeOrder);
    }


    /**
     * 订单收货
     */
    @AppLog(value = "订单收货", type = 1)
    @PostMapping("/order/take")
    @ApiOperation(value = "订单收货",notes = "订单收货")
    public ApiResult<Boolean> orderTake(@Validated @RequestBody DoOrderParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        storeOrderService.takeOrder(param.getUni(),uid);
        return ApiResult.ok();
    }

    /**
     * 订单产品信息
     */
    @PostMapping("/order/product")
    @ApiOperation(value = "订单产品信息",notes = "订单产品信息")
    public ApiResult<OrderCartInfoVo> product(@Validated @RequestBody ProductOrderParam param){
        return ApiResult.ok(orderSupplyService.getProductOrder(param.getUnique()));
    }

    /**
     * 订单评价
     */
    @AppLog(value = "订单评价", type = 1)
    @PostMapping("/order/comment")
    @ApiOperation(value = "订单评价",notes = "订单评价")
    public ApiResult<Boolean> comment(@Valid @RequestBody ProductReplyParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        storeOrderService.orderComment(yxUser,param.getUnique(),
                param.getComment(),
                param.getPics(),param.getProductScore(),param.getServiceScore());
        return ApiResult.ok();
    }


    /**
     * 订单删除
     */
    @AppLog(value = "订单删除", type = 1)
    @PostMapping("/order/del")
    @ApiOperation(value = "订单删除",notes = "订单删除")
    public ApiResult<Boolean> orderDel(@Validated @RequestBody DoOrderParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        storeOrderService.removeOrder(param.getUni(),uid);
        return ApiResult.ok();
    }

    /**
     * 订单退款理由
     */
    @GetMapping("/order/refund/reason")
    @ApiOperation(value = "订单退款理由",notes = "订单退款理由")
    public ApiResult<Object> refundReason(){
        ArrayList<String> list = new ArrayList<>();
        list.add("收货地址填错了");
        list.add("与描述不符");
        list.add("信息填错了，重新拍");
        list.add("收到商品损坏了");
        list.add("未按预定时间发货");
        list.add("其它原因");

        return ApiResult.ok(list);
    }

    /**
     * 订单退款审核
     */
    @AppLog(value = "订单退款审核", type = 1)
    @PostMapping("/order/refund/verify")
    @ApiOperation(value = "订单退款审核",notes = "订单退款审核")
    public ApiResult<Boolean> refundVerify(@RequestBody RefundParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        storeOrderService.orderApplyRefund(param.getRefundReasonWapExplain(),
                param.getRefundReasonWapImg(),
                param.getText(),
                param.getUni(),uid);
        return ApiResult.ok();
    }

    /**
     * 订单取消   未支付的订单回退积分,回退优惠券,回退库存
     */
    @AppLog(value = "订单取消", type = 1)
    @PostMapping("/order/cancel")
    @ApiOperation(value = "订单取消",notes = "订单取消")
    public ApiResult<Boolean> cancelOrder(@Validated @RequestBody HandleOrderParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        storeOrderService.cancelOrder(param.getId(),uid);
        return ApiResult.ok();
    }



    /**
     * 获取物流信息
     */
    @PostMapping("/order/express")
    @ApiOperation(value = "获取物流信息",notes = "获取物流信息")
    public ApiResult<ExpressInfo> express( @RequestBody ExpressParam expressInfoDo){

        //顺丰轨迹查询处理
        String lastFourNumber = "";
        if (expressInfoDo.getShipperCode().equals(ShipperCodeEnum.SF.getValue())) {
            YxStoreOrderDto yxStoreOrderDto;
            yxStoreOrderDto = storeOrderService.getOrderDetail(Long.valueOf(expressInfoDo.getOrderCode()));
            lastFourNumber = yxStoreOrderDto.getUserPhone();
            if (lastFourNumber.length()==11) {
                lastFourNumber = StrUtil.sub(lastFourNumber,lastFourNumber.length(),-4);
            }
        }

        ExpressService expressService = ExpressAutoConfiguration.expressService();
        ExpressInfo expressInfo = expressService.getExpressInfo(expressInfoDo.getOrderCode(),
                expressInfoDo.getShipperCode(), expressInfoDo.getLogisticCode(),lastFourNumber);
        if(!expressInfo.isSuccess()) {
            throw new YshopException(expressInfo.getReason());
        }
        return ApiResult.ok(expressInfo);
    }


    /**
     * 订单核销
     */
    @AppLog(value = "订单核销", type = 1)
    @PostMapping("/order/order_verific")
    @ApiOperation(value = "订单核销",notes = "订单核销")
    public ApiResult<Object> orderVerify( @RequestBody OrderVerifyParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxStoreOrderQueryVo orderQueryVo = storeOrderService.verificOrder(param.getVerifyCode(),
                param.getIsConfirm(),uid);
        if(orderQueryVo != null) {
            return ApiResult.ok(orderQueryVo);
        }

        return ApiResult.ok("核销成功");
    }


    /**
     * 回退库存，远程调用接口
     * @param orderId
     */
    @GetMapping("/order/retrunStock")
    void retrunStock(@RequestParam(value = "orderId")String orderId){
        storeOrderService.returnStock(orderId);
    }

    @AnonymousAccess
    @GetMapping(value = "/order/refundSucceed")
    public void refundSucceed(@RequestParam(value = "id")Long id,@RequestParam(value = "refundStatus") Integer refundStatus,@RequestParam(value = "refundPrice") BigDecimal refundPrice){
        YxStoreOrder storeOrder = new YxStoreOrder();
        //修改状态
        storeOrder.setId(id);
        storeOrder.setRefundStatus(refundStatus);
        storeOrder.setRefundPrice(refundPrice);
        storeOrderService.updateById(storeOrder);
    }

}

