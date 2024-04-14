/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.controller.admin.sales;

import cn.hutool.core.util.ObjectUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.OrderInfoEnum;
import co.yixiang.common.core.enums.PayTypeEnum;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.order.service.YxStoreOrderService;
import co.yixiang.mall.biz.service.admin.sales.service.StoreAfterSalesService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserService;
import co.yixiang.mall.common.mall.vo.YxUserQueryVo;
import co.yixiang.mall.common.order.vo.YxStoreOrderQueryVo;
import co.yixiang.mall.common.sales.domain.StoreAfterSales;
import co.yixiang.mall.common.sales.param.SalesCheckDto;
import co.yixiang.mall.common.sales.param.YxStoreAfterSalesDto;
import co.yixiang.mall.common.sales.param.YxStoreAfterSalesQueryCriteria;
import co.yixiang.weixin.common.weixin.feign.RemoteWeixinService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;

/**
 * 售后管理
 *
 * @author yshop
 * @date 2022/01/02
 */
@Api(tags = "商城:售后管理")
@RestController
@RequestMapping("/yxStoreAfterSales")
@Slf4j
@SuppressWarnings("unchecked")
public class StoreAfterSalesController {

    private final StoreAfterSalesService storeAfterSalesService;
    private final RemoteWeixinService weixinPayService;
    private final YxStoreOrderService storeOrderService;
    private final IGenerator generator;
    private final YxUserService userService;

    public StoreAfterSalesController(StoreAfterSalesService storeAfterSalesService, RemoteWeixinService weixinPayService, YxStoreOrderService storeOrderService, IGenerator generator, YxUserService userService) {
        this.storeAfterSalesService = storeAfterSalesService;
        this.weixinPayService = weixinPayService;
        this.storeOrderService = storeOrderService;
        this.generator = generator;
        this.userService = userService;
    }

    /**
     * 审核
     */
    @ApiOperation("审核")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:edit')")
    @PostMapping(value = "/salesCheck")
    @Transactional
    public ResponseEntity salesCheck(@RequestBody SalesCheckDto salesCheckDto) {
        Object salesCheck = storeAfterSalesService.salesCheck(salesCheckDto.getSalesId(), salesCheckDto.getOrderCode(),
                salesCheckDto.getApprovalStatus(), salesCheckDto.getConsignee(), salesCheckDto.getPhoneNumber(),
                salesCheckDto.getAddress());
        StoreAfterSales storeAfterSales = storeAfterSalesService.lambdaQuery()
                .eq(StoreAfterSales::getOrderCode, salesCheckDto.getOrderCode())
                .eq(StoreAfterSales::getId, salesCheckDto.getSalesId())
                .one();
        if (salesCheckDto.getApprovalStatus().equals(0) && storeAfterSales.getServiceType() == 0) {
            BigDecimal bigDecimal = new BigDecimal("100");
            int payPrice = bigDecimal.multiply(storeAfterSales.getRefundAmount()).intValue();
            YxStoreOrderQueryVo orderInfo = storeOrderService.getOrderInfo(salesCheckDto.getOrderCode(), null);
            if (PayTypeEnum.WEIXIN.getValue().equals(orderInfo.getPayType())) {
                checkOrderInfo(orderInfo);
                weixinPayService.refundOrder(salesCheckDto.getOrderCode(), payPrice);
                // 回滚库存、退积分、退优惠券
                // storeOrderService.returnStock(salesCheckDto.getOrderCode());
            } else {
                storeOrderService.orderRefund(salesCheckDto.getOrderCode(), storeAfterSales.getRefundAmount(), 1, storeAfterSales.getId());
            }
        }
        return new ResponseEntity<>(salesCheck, HttpStatus.OK);
    }

    /**
     * 判断订单信息
     *
     * @param orderInfo 订单信息
     */
    private void checkOrderInfo(YxStoreOrderQueryVo orderInfo) {
        if (ObjectUtil.isNull(orderInfo)) {
            throw new YshopException("订单不存在");
        }
        YxUserQueryVo userQueryVo = userService.getYxUserById(orderInfo.getUid());
        if (ObjectUtil.isNull(userQueryVo)) {
            throw new YshopException("用户不存在");
        }
        if (OrderInfoEnum.REFUND_STATUS_2.getValue().equals(orderInfo.getRefundStatus())) {
            throw new YshopException("订单已经退款了哦！");
        }
    }

    /**
     * 打款
     */
    @ApiOperation("打款")
    @PostMapping(value = "/makeMoney")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:edit')")
    public ResponseEntity makeMoney(@RequestParam(value = "salesId") Long salesId, @RequestParam("orderCode") String orderCode) {
        StoreAfterSales sales = storeAfterSalesService.makeMoney(salesId, orderCode);
        BigDecimal bigDecimal = new BigDecimal("100");
        int payPrice = bigDecimal.multiply(sales.getRefundAmount()).intValue();
        YxStoreOrderQueryVo orderInfo = storeOrderService.getOrderInfo(orderCode, null);
        if (PayTypeEnum.WEIXIN.getValue().equals(orderInfo.getPayType())) {
            checkOrderInfo(orderInfo);
            weixinPayService.refundOrder(orderCode, payPrice);
            // 回滚库存、退积分、退优惠券
            // storeOrderService.returnStock(sales.getOrderCode());
        } else {
            storeOrderService.orderRefund(orderCode, sales.getRefundAmount(), 1, salesId);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:list')")
    public void download(HttpServletResponse response, YxStoreAfterSalesQueryCriteria criteria) throws IOException {
        storeAfterSalesService.download(generator.convert(storeAfterSalesService.queryAll(criteria), YxStoreAfterSalesDto.class), response);
    }

    @GetMapping(value = "/sales/List")
    @ApiOperation("查询售后")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:list')")
    public ResponseEntity<Map<String, Object>> getYxStoreAfterSaless(YxStoreAfterSalesQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(storeAfterSalesService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @ApiOperation("新增售后")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody StoreAfterSales resources){
        return new ResponseEntity<>(storeAfterSalesService.save(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @ApiOperation("修改售后")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody StoreAfterSales resources){
        storeAfterSalesService.updateById(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @ApiOperation("删除售后")
        @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:del')")
    @DeleteMapping
    public ResponseEntity<Object> deleteAll(@RequestBody Long[] ids) {
        Arrays.asList(ids).forEach(storeAfterSalesService::removeById);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
