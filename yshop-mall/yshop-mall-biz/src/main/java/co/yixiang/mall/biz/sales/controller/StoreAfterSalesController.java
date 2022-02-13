/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.sales.controller;

import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.sales.service.StoreAfterSalesService;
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
    private final RemoteWeixinService weixinService;
    private final IGenerator generator;

    public StoreAfterSalesController(StoreAfterSalesService storeAfterSalesService, RemoteWeixinService weixinService, IGenerator generator) {
        this.storeAfterSalesService = storeAfterSalesService;
        this.weixinService = weixinService;
        this.generator = generator;
    }


    /**
     * 审核
     *
     * @param salesCheckDto 销售检查dto
     * @return {@link ResponseEntity}
     */
    @ApiOperation("审核")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:edit')")
    @PostMapping(value = "/salesCheck")
    public ResponseEntity salesCheck(@RequestBody SalesCheckDto salesCheckDto) {
        return new ResponseEntity<>(storeAfterSalesService.salesCheck(salesCheckDto.getSalesId(), salesCheckDto.getOrderCode(), salesCheckDto.getApprovalStatus(), salesCheckDto.getConsignee(), salesCheckDto.getPhoneNumber(), salesCheckDto.getAddress()), HttpStatus.OK);
    }

    /**
     * 打款
     *
     * @param salesId   售后id
     * @param orderCode 订单id
     * @return {@link ResponseEntity}
     */
    @ApiOperation("打款")
    @PostMapping(value = "/makeMoney")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreAfterSales:edit')")
    public ResponseEntity makeMoney(@RequestParam(value = "salesId") Long salesId, @RequestParam("orderCode") String orderCode) {
        StoreAfterSales sales = storeAfterSalesService.makeMoney(salesId, orderCode);
        BigDecimal bigDecimal = new BigDecimal("100");
        int payPrice = bigDecimal.multiply(sales.getRefundAmount()).intValue();
        weixinService.refundOrder(orderCode, payPrice);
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
