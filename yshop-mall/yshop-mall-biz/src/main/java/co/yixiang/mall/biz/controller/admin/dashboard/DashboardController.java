/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.controller.admin.dashboard;

import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.dashboard.service.DashboardService;
import co.yixiang.mall.common.dashboard.domain.ShoppingProductDayRecord;
import co.yixiang.mall.common.dashboard.dto.ProductDayRecordQueryCriteria;
import co.yixiang.mall.common.dashboard.vo.ProductRankingVo;
import co.yixiang.mall.common.dashboard.vo.ShoppingProductDataVo;
import co.yixiang.mall.common.dashboard.vo.TradeDataVo;
import co.yixiang.mall.common.dashboard.vo.TradingDataVo;
import co.yixiang.mall.common.dashboard.vo.UserAreaDataVo;
import co.yixiang.mall.common.dashboard.vo.UserChannelDataVo;
import co.yixiang.mall.common.dashboard.vo.UserOverviewDateVo;
import co.yixiang.mall.common.dashboard.vo.UserSexDataVo;
import co.yixiang.mall.common.dashboard.vo.UserTotalVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
* @author yshop
* @date 2023-01-10
*/
@AllArgsConstructor
@Api(tags = "dashboard管理")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final IGenerator generator;

    @GetMapping("/channel")
    @Log("用户渠道数据")
    @ApiOperation("用户渠道数据")
    // @PreAuthorize("hasAnyAuthority('admin','dashboard:list')")
    public ResponseEntity<List<UserChannelDataVo>> getChannelData(){
        return new ResponseEntity<>(dashboardService.getChannelData(),HttpStatus.OK);
    }

    @GetMapping("/sex")
    @Log("用户性别数据")
    @ApiOperation("用户性别数据")
    // @PreAuthorize("hasAnyAuthority('admin','dashboard:list')")
    public ResponseEntity<List<UserSexDataVo>> getSexData(){
        return new ResponseEntity<>(dashboardService.getSexData(),HttpStatus.OK);
    }

    @GetMapping("/area")
    @Log("用户区域数据")
    @ApiOperation("用户区域数据")
    // @PreAuthorize("hasAnyAuthority('admin','dashboard:list')")
    public ResponseEntity<List<UserAreaDataVo>> getAreaData(){
        return new ResponseEntity<>(dashboardService.getAreaData(),HttpStatus.OK);
    }

    @GetMapping("/overview")
    @Log("用户概览")
    @ApiOperation("用户概览")
    // @PreAuthorize("hasAnyAuthority('admin','dashboard:list')")
    public ResponseEntity<TradingDataVo> getOverview(@RequestParam(value = "dateLimit", defaultValue = "") String dateLimit){
        return new ResponseEntity<>(dashboardService.getOverview(dateLimit),HttpStatus.OK);
    }

    @ApiOperation(value = "用户概览列表")
    @GetMapping(value = "/overview/list")
    public ResponseEntity<List<UserOverviewDateVo>> getOverviewList(@RequestParam(value = "dateLimit", defaultValue = "") String dateLimit) {
        return new ResponseEntity<>(dashboardService.getOverviewList(dateLimit),HttpStatus.OK);
    }


    @GetMapping("/ranking")
    @Log("查询商品排行榜")
    @ApiOperation("查询商品排行榜")
    public ResponseEntity<PageResult<ProductRankingVo>> getYxStoreCustomers(ProductDayRecordQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(dashboardService.getRanking(criteria,pageable),HttpStatus.OK);
    }

    @GetMapping("/trend")
    @Log("查询商品趋势数据")
    @ApiOperation("查询商品趋势数据")
    public ResponseEntity<List<ShoppingProductDayRecord>> getTrendDataByDate(@RequestParam(value = "dateLimit") String dateLimit){
        return new ResponseEntity<>(dashboardService.getTrendDataByDate(dateLimit),HttpStatus.OK);
    }

    @GetMapping(value = "/getProductDayData")
    @Log("查询商品趋势数据")
    @ApiOperation(value = "商品统计数据")
    public ResponseEntity<ShoppingProductDataVo> getProductDayDataByDate(@RequestParam(value = "dateLimit") String dateLimit) {
        return new ResponseEntity<>(dashboardService.getProductDayDataByDate(dateLimit),HttpStatus.OK);
    }


    @GetMapping(value = "/getTradeDataByDate")
    @Log("查询交易统计数据")
    @ApiOperation(value = "查询交易统计数据")
    public ResponseEntity<TradeDataVo> getTradeDataByDate() {
        return new ResponseEntity<>(dashboardService.getTradeDataByDate(),HttpStatus.OK);
    }


    @GetMapping(value = "/getUserTotal")
    @Log("统计用户数据")
    @ApiOperation(value = "统计用户数据")
    public ResponseEntity<UserTotalVo> getUserTotal() {
        return new ResponseEntity<>(dashboardService.getUserTotal(),HttpStatus.OK);
    }



}
