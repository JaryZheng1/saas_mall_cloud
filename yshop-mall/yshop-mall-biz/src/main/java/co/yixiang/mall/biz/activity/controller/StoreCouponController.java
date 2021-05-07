/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.biz.activity.controller;

import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.CouponEnum;
import co.yixiang.common.log.annotation.Log;
import co.yixiang.mall.biz.activity.service.YxStoreCouponService;
import co.yixiang.mall.common.activity.domain.YxStoreCoupon;
import co.yixiang.mall.common.activity.dto.YxStoreCouponQueryCriteria;
import co.yixiang.common.core.annotation.ForbidSubmit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
/**
* @author hupeng
* @date 2019-11-09
*/
@Api(tags = "商城:优惠券管理")
@RestController
@RequestMapping
public class StoreCouponController {

    private final YxStoreCouponService yxStoreCouponService;

    public StoreCouponController(YxStoreCouponService yxStoreCouponService) {
        this.yxStoreCouponService = yxStoreCouponService;
    }

    @Log("查询")
    @ApiOperation(value = "查询")
    @GetMapping(value = "/yxStoreCoupon")
    @PreAuthorize("hasAnyAuthority('admin','YXSTORECOUPON_ALL','YXSTORECOUPON_SELECT')")
    public ResponseEntity getYxStoreCoupons(YxStoreCouponQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yxStoreCouponService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @Log("新增")
    @ForbidSubmit
    @ApiOperation(value = "新增")
    @PostMapping(value = "/yxStoreCoupon")
    @PreAuthorize("hasAnyAuthority('admin','YXSTORECOUPON_ALL','YXSTORECOUPON_CREATE')")
    public ResponseEntity create(@Validated @RequestBody YxStoreCoupon resources){
        if(CouponEnum.TYPE_1.getValue().equals(resources.getType())
                && StrUtil.isEmpty(resources.getProductId())){
            throw new YshopException("请选择商品");
        }
        if(resources.getCouponPrice().compareTo(resources.getUseMinPrice()) >= 0) {
            throw new YshopException("优惠券金额不能高于最低消费金额");
        }
        return new ResponseEntity<>(yxStoreCouponService.save(resources),HttpStatus.CREATED);
    }

    @Log("修改")
    @ForbidSubmit
    @ApiOperation(value = "修改")
    @PutMapping(value = "/yxStoreCoupon")
    @PreAuthorize("hasAnyAuthority('admin','YXSTORECOUPON_ALL','YXSTORECOUPON_EDIT')")
    public ResponseEntity update(@Validated @RequestBody YxStoreCoupon resources){
        if(CouponEnum.TYPE_1.getValue().equals(resources.getType())
                && StrUtil.isEmpty(resources.getProductId())){
            throw new YshopException("请选择商品");
        }
        if(resources.getCouponPrice().compareTo(resources.getUseMinPrice()) >= 0) {
            throw new YshopException("优惠券金额不能高于最低消费金额");
        }
        yxStoreCouponService.saveOrUpdate(resources);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }


    @Log("删除")
    @ForbidSubmit
    @ApiOperation(value = "删除")
    @DeleteMapping(value = "/yxStoreCoupon/{id}")
    @PreAuthorize("hasAnyAuthority('admin','YXSTORECOUPON_ALL','YXSTORECOUPON_DELETE')")
    public ResponseEntity delete(@PathVariable Integer id){
        yxStoreCouponService.removeById(id);
        return new ResponseEntity(HttpStatus.OK);
    }
}
