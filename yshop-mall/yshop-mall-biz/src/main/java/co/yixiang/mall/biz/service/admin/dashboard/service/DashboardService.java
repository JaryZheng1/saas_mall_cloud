/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */

package co.yixiang.mall.biz.service.admin.dashboard.service;

import co.yixiang.common.mproot.domain.PageResult;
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
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
* @author yshop
* @date 2022-12-11
*/
public interface DashboardService {

    /**
     * 获取用户性别数据
     * @return List
     */
    List<UserSexDataVo> getSexData();


    /**
     * 获取用户区域数据
     * @return List
     */
    List<UserAreaDataVo> getAreaData();

    /**
     * 交易统计概览
     * @param dateLimit 时间参数
     * @return TradingDataResponse
     */
    TradingDataVo getOverview(String dateLimit);


    /**
     * 用户概览数据列表（导出使用）
     * @param dateLimit 时间参数
     * @return UserOverviewResponse
     */
    List<UserOverviewDateVo> getOverviewList(String dateLimit);


    /**
     * 获取用户渠道数据
     * @return List
     */
    List<UserChannelDataVo> getChannelData();

    /**
     * 获取商品排行榜
     *
     * @param criteria 查询参数
     * @param pageable 分页参数
     * @return CommonPage
     */
    PageResult<ProductRankingVo> getRanking(ProductDayRecordQueryCriteria criteria, Pageable pageable);


    /**
     * 商品趋势数据
     * @param dateLimit 日期参数
     * @return List
     */
    List<ShoppingProductDayRecord> getTrendDataByDate(String dateLimit);

    /**
     * 根据日期获取统计数据(商城维度)
     *
     * @param dateLimit 日期参数
     * @return ShoppingProductDataVo
     */
    ShoppingProductDataVo getProductDayDataByDate(String dateLimit);

    /**
     * 交易统计数据查询
     *
     * @return TradeDataVo
     */
    TradeDataVo getTradeDataByDate();


    /**
     * 统计用户数据
     *
     * @return UserTotalVo
     */
    UserTotalVo getUserTotal();

    /**
     * 每天零点1分自动统计dashboard数据
     */
    void autoStatistics();
}
