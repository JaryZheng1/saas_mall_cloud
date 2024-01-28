/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.dashboard.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.CacheConstants;
import co.yixiang.common.core.constant.Constants;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.mall.biz.service.admin.dashboard.service.DashboardService;
import co.yixiang.mall.biz.service.admin.dashboard.service.ProductDayRecordService;
import co.yixiang.mall.biz.service.admin.dashboard.service.ShoppingProductDayRecordService;
import co.yixiang.mall.biz.service.admin.dashboard.service.TradingDayRecordService;
import co.yixiang.mall.biz.service.admin.order.service.YxStoreOrderCartInfoService;
import co.yixiang.mall.biz.service.admin.order.service.YxStoreOrderService;
import co.yixiang.mall.biz.service.admin.order.service.YxStoreOrderStatusService;
import co.yixiang.mall.biz.service.admin.product.service.YxStoreProductRelationService;
import co.yixiang.mall.biz.service.admin.product.service.YxStoreProductService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserBillService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserRechargeService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserService;
import co.yixiang.mall.common.dashboard.domain.ProductDayRecord;
import co.yixiang.mall.common.dashboard.domain.ShoppingProductDayRecord;
import co.yixiang.mall.common.dashboard.domain.TradingDayRecord;
import co.yixiang.mall.common.dashboard.dto.ProductDayRecordDto;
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
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.dto.YxUserDto;
import co.yixiang.mall.common.product.domain.YxStoreProduct;
import com.github.pagehelper.PageInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author yshop
* @date 2022-12-11
*/
@Slf4j
@Service
@AllArgsConstructor
//@CacheConfig(cacheNames = "productDayRecord")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class DashboardServiceImpl implements DashboardService {

    private final IGenerator generator;

    private final YxUserService userService;
    private final YxStoreOrderService storeOrderService;

    private YxStoreOrderCartInfoService storeOrderCartInfoService;
    private final TradingDayRecordService tradingDayRecordService;
    private final YxStoreOrderStatusService storeOrderStatusService;
    private final YxUserRechargeService userRechargeService;
    private final YxUserBillService userBillService;
    private final ProductDayRecordService productDayRecordService;
    private final YxStoreProductService storeProductService;

    private final RedisUtils redisUtil;

    private final YxStoreProductRelationService storeProductRelationService;

    private final TransactionTemplate transactionTemplate;
    private final ShoppingProductDayRecordService shoppingProductDayRecordService;
    private final YxStoreProductRelationService productRelationService;



    @Override
    public List<UserSexDataVo> getSexData() {
        List<YxUserDto> userList = userService.getSexData();
        return userList.stream().map(e -> {
            UserSexDataVo response = new UserSexDataVo();
            response.setSex(e.getSex());
            response.setNum(e.getSexCount());
            return response;
        }).collect(Collectors.toList());
    }

    @Override
    public List<UserAreaDataVo> getAreaData() {
        List<String> areaList = getAreaList();
        // 获取所有的用户id跟地址
        List<YxUser> userList = userService.findIdAndAddresList();
        // 根据省份分割用户
        Map<String, List<Long>> areaMap = MapUtil.newHashMap();
        areaList.forEach(e -> {
            areaMap.put(e, CollUtil.newArrayList());
        });
        areaList.forEach(e -> {
            for (int i = 0; i < userList.size();) {
                YxUser user = userList.get(i);
                if (user.getAddres().contains(e)) {
                    areaMap.get(e).add(user.getUid());
                    userList.remove(i);
                    continue;
                }
                i++;
            }
        });
        areaMap.put("其他", userList.stream().map(YxUser::getUid).collect(Collectors.toList()));
        // 查询其它数据
        return areaMap.entrySet().stream().map(e -> {
            UserAreaDataVo response = new UserAreaDataVo();
            response.setArea(e.getKey());
            List<Long> uidList = e.getValue();
            if (CollUtil.isEmpty(uidList)) {
                response.setUserNum(0);
                response.setPayUserNum(0);
                response.setPayAmount(new BigDecimal("0.00"));
            } else {
                // 累计用户数量
                response.setUserNum(uidList.size());
                // 成交用户数量
                response.setPayUserNum(storeOrderService.getOrderPayUserNumByUidList(uidList));
                // 支付金额
                response.setPayAmount(storeOrderService.getPayOrderAmountByUidList(uidList));
            }
            return response;
        }).collect(Collectors.toList());
    }

    @Override
    public TradingDataVo getOverview(String dateLimit) {
        if (StrUtil.isBlank(dateLimit)) {
            throw new BadRequestException("日期参数不能为空");
        }
        // 判断时间类型
        if (Constants.SEARCH_DATE_DAY.equals(dateLimit)) {
            // 获取今天的数据(所有数据现查)
            TradingDayRecord nowDayData = getTradeNowDate();
            // 获取昨天的数据
            DateTime yesterday = DateUtil.yesterday();
            String yesterdayStr = yesterday.toString("yyyy-MM-dd");
            TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
            // 计算环比，返回对象
            return getCommonResponse(nowDayData, yesterdayData);
        }
        if (Constants.SEARCH_DATE_YESTERDAY.equals(dateLimit)) {
            // 获取昨天的数据
            DateTime yesterday = DateUtil.yesterday();
            String yesterdayStr = yesterday.toString("yyyy-MM-dd");
            TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
            // 获取更前一天的数据
            String beforeDay = DateUtil.offsetDay(yesterday, -1).toString("yyyy-MM-dd");
            TradingDayRecord beforeDayDta = tradingDayRecordService.getByDate(beforeDay);
            // 计算环比，返回对象
            return getCommonResponse(yesterdayData, beforeDayDta);
        }
        // 时间段数据查询(包含7天、30天、周、月、年)
        if (Constants.SEARCH_DATE_LATELY_7.equals(dateLimit)) {// 7天
            // 分别获取今天、前6天的数据，数据相加
            DateTime nowDate = DateUtil.date();
            // 获取今天的数据(所有数据现查)
            TradingDayRecord nowDayData = getTradeNowDate();
            // 获取往前推七天的日期跟昨天的日期
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -6).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            TradingDayRecord intervalDate = tradingDayRecordService.getByTimeInterval(beforeSevenDateStr, yesterdayStr);
            intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
            intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
            intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
            intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
            intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
            intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
            intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
            intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
            intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));

            // 获取前14天-前8天这个区间的数据
            String beforeFourteenDateStr = DateUtil.offsetDay(nowDate, -13).toString("yyyy-MM-dd");
            String beforeEightDateStr = DateUtil.offsetDay(nowDate, -7).toString("yyyy-MM-dd");
            TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeFourteenDateStr, beforeEightDateStr);
            // 计算环比，返回对象
            return getCommonResponse(intervalDate, intervalDate2);
        }
        // 30天
        if (Constants.SEARCH_DATE_LATELY_30.equals(dateLimit)) {
            DateTime nowDate = DateUtil.date();
            // 获取今天的数据(所有数据现查)
            TradingDayRecord nowDayData = getTradeNowDate();
            // 获取往前推30天的日期跟昨天的日期
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -29).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            TradingDayRecord intervalDate = tradingDayRecordService.getByTimeInterval(beforeSevenDateStr, yesterdayStr);
            intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
            intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
            intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
            intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
            intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
            intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
            intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
            intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
            intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));

            // 获取前14天-前8天这个区间的数据
            String beforeFourteenDateStr = DateUtil.offsetDay(nowDate, -59).toString("yyyy-MM-dd");
            String beforeEightDateStr = DateUtil.offsetDay(nowDate, -30).toString("yyyy-MM-dd");
            TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeFourteenDateStr, beforeEightDateStr);
            // 计算环比，返回对象
            return getCommonResponse(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_WEEK.equals(dateLimit)) {// 周
            // 判断今天是否是本周第一天
            int dayOfWeek = DateUtil.thisDayOfWeek();
            DateTime nowDate = DateUtil.date();
            TradingDayRecord intervalDate = new TradingDayRecord();
            if (dayOfWeek == 2) {// 周一
                // 获取今天的数据(所有数据现查)
                intervalDate = getTradeNowDate();
            } else if (dayOfWeek == 3) {// 周二
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
                intervalDate.setProductOrderNum(yesterdayData.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(yesterdayData.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(yesterdayData.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(yesterdayData.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(yesterdayData.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(yesterdayData.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(yesterdayData.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(yesterdayData.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(yesterdayData.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            } else {
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取周一到现在的数据
                String weekStartDateStr = DateUtil.beginOfWeek(nowDate).toString("yyyy-MM-dd");
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                intervalDate = tradingDayRecordService.getByTimeInterval(weekStartDateStr, yesterdayStr);
                intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            }

            // 获取上一周的数据
            DateTime offsetWeek = DateUtil.offsetWeek(nowDate, -1);
            String beforeWeekStartDateStr = DateUtil.beginOfWeek(offsetWeek).toString("yyyy-MM-dd");
            String beforeWeekEndDateStr = DateUtil.endOfWeek(offsetWeek).toString("yyyy-MM-dd");
            TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeWeekStartDateStr, beforeWeekEndDateStr);
            // 计算环比，返回对象
            return getCommonResponse(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_MONTH.equals(dateLimit)) {// 月
            // 判断今天是否是本月第一天
            int dayOfMonth = DateUtil.thisDayOfMonth();
            DateTime nowDate = DateUtil.date();
            TradingDayRecord intervalDate = new TradingDayRecord();
            if (dayOfMonth == 1) {// 一号
                // 获取今天的数据(所有数据现查)
                intervalDate = getTradeNowDate();
            } else if (dayOfMonth == 2) {// 二号
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
                intervalDate.setProductOrderNum(yesterdayData.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(yesterdayData.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(yesterdayData.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(yesterdayData.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(yesterdayData.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(yesterdayData.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(yesterdayData.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(yesterdayData.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(yesterdayData.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            } else {
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取月初到现在的数据
                String monthStartDateStr = DateUtil.beginOfMonth(nowDate).toString("yyyy-MM-dd");
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                intervalDate = tradingDayRecordService.getByTimeInterval(monthStartDateStr, yesterdayStr);
                intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            }

            // 获取上一月的数据
            DateTime offsetMonth = DateUtil.offsetMonth(nowDate, -1);
            String beforeMonthStartDateStr = DateUtil.beginOfMonth(offsetMonth).toString("yyyy-MM-dd");
            String beforeMonthEndDateStr = DateUtil.endOfMonth(offsetMonth).toString("yyyy-MM-dd");
            TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeMonthStartDateStr, beforeMonthEndDateStr);
            // 计算环比，返回对象
            return getCommonResponse(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_YEAR.equals(dateLimit)) {// 年
            // 判断今天是否是本年第一天
            DateTime nowDate = DateUtil.date();
            TradingDayRecord intervalDate = new TradingDayRecord();
            // 获取当年的开始日期
            String beginOfYear = DateUtil.beginOfYear(nowDate).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            if (beginOfYear.equals(nowDate.toString("yyyy-MM-dd"))) {// 第一天
                // 获取今天的数据(所有数据现查)
                intervalDate = getTradeNowDate();
            } else if (beginOfYear.equals(yesterdayStr)) {// 第二天
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取昨天的数据
                TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
                intervalDate.setProductOrderNum(yesterdayData.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(yesterdayData.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(yesterdayData.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(yesterdayData.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(yesterdayData.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(yesterdayData.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(yesterdayData.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(yesterdayData.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(yesterdayData.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            } else {
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取年初到现在的数据
                intervalDate = tradingDayRecordService.getByTimeInterval(beginOfYear, yesterdayStr);
                intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
                intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
                intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
                intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
                intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
                intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
                intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
                intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
                intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));
            }

            // 获取上一年的数据

            DateTime offsetYear = DateUtil.offsetDay(DateUtil.beginOfYear(nowDate), -1);
            String beforeYearStartDateStr = DateUtil.beginOfYear(offsetYear).toString("yyyy-MM-dd");
            String beforeYearEndDateStr = DateUtil.endOfYear(offsetYear).toString("yyyy-MM-dd");
            TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeYearStartDateStr, beforeYearEndDateStr);
            // 计算环比，返回对象
            return getCommonResponse(intervalDate, intervalDate2);
        }
        // 自定义时间,切割时间
        String[] split = dateLimit.split(",");
        if (split.length < 2) {
            throw new BadRequestException("请选择正确的时间范围");
        }
        DateTime startDate = DateUtil.parseDate(split[0]);
        DateTime endDate = DateUtil.parseDate(split[1]);
        // 是否是同一天
        if (DateUtil.isSameDay(startDate, endDate)) {
            String dateStr = startDate.toString("yyyy-MM-dd");
            // 判断时间是否是今天
            if (DateUtil.isSameDay(startDate, DateUtil.date())) {
                // 获取今天的数据(所有数据现查)
                TradingDayRecord nowDayData = getTradeNowDate();
                // 获取昨天的数据
                DateTime yesterday = DateUtil.yesterday();
                String yesterdayStr = yesterday.toString("yyyy-MM-dd");
                TradingDayRecord yesterdayData = tradingDayRecordService.getByDate(yesterdayStr);
                // 计算环比，返回对象
                return getCommonResponse(nowDayData, yesterdayData);
            }
            // 不是今天
            TradingDayRecord dayData = tradingDayRecordService.getByDate(dateStr);
            String beforeDateStr = DateUtil.offsetDay(startDate, -1).toString("yyyy-MM-dd");
            TradingDayRecord beforeDayData = tradingDayRecordService.getByDate(beforeDateStr);
            // 计算环比，返回对象
            return getCommonResponse(dayData, beforeDayData);
        }
        // 判断开始时间是否大于结束时间
        if (startDate.compareTo(endDate) >= 0) {
            throw new BadRequestException("请选择正确的时间范围");
        }
        // 获取两个日期间隔了多少天
        long between = DateUtil.between(startDate, endDate, DateUnit.DAY);
        TradingDayRecord intervalDate = new TradingDayRecord();
        // 判断结束时间是否是今天
        if (DateUtil.isSameDay(startDate, DateUtil.date())) {
            // 获取今天的数据(所有数据现查)
            TradingDayRecord nowDayData = getTradeNowDate();
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            intervalDate = tradingDayRecordService.getByTimeInterval(startDate.toString("yyyy-MM-dd"), yesterdayStr);
            intervalDate.setProductOrderNum(intervalDate.getProductOrderNum() + nowDayData.getProductOrderNum());
            intervalDate.setProductOrderPayNum(intervalDate.getProductOrderPayNum() + nowDayData.getProductOrderPayNum());
            intervalDate.setProductOrderPayFee(intervalDate.getProductOrderPayFee().add(nowDayData.getProductOrderPayFee()));
            intervalDate.setProductOrderRefundNum(intervalDate.getProductOrderRefundNum() + nowDayData.getProductOrderRefundNum());
            intervalDate.setProductOrderRefundFee(intervalDate.getProductOrderRefundFee().add(nowDayData.getProductOrderRefundFee()));
            intervalDate.setRechargeOrderNum(intervalDate.getRechargeOrderNum() + nowDayData.getRechargeOrderNum());
            intervalDate.setRechargeOrderFee(intervalDate.getRechargeOrderFee().add(nowDayData.getRechargeOrderFee()));
            intervalDate.setBalancePayFee(intervalDate.getBalancePayFee().add(nowDayData.getBalancePayFee()));
            intervalDate.setBrokerageFee(intervalDate.getBrokerageFee().add(nowDayData.getBrokerageFee()));
        } else {
            intervalDate = tradingDayRecordService.getByTimeInterval(startDate.toString("yyyy-MM-dd"), endDate.toString("yyyy-MM-dd"));
        }
        // 获取前一个区间的数据
        String beforeDateStr = DateUtil.offsetDay(startDate, -((int) between + 1)).toString("yyyy-MM-dd");
        String beforeEndDateStr = DateUtil.offsetDay(startDate, -1).toString("yyyy-MM-dd");
        TradingDayRecord intervalDate2 = tradingDayRecordService.getByTimeInterval(beforeDateStr, beforeEndDateStr);
        // 计算环比，返回对象
        return getCommonResponse(intervalDate, intervalDate2);
    }

    @Override
    public List<UserOverviewDateVo> getOverviewList(String dateLimit) {
        if (StrUtil.isBlank(dateLimit)) {
            throw new YshopException("日期参数不能为空");
        }
        List<UserOverviewDateVo> responsesList = CollUtil.newArrayList();
        // 判断时间类型
        if (Constants.SEARCH_DATE_DAY.equals(dateLimit)) {
            // 获取今天的数据(所有数据现查)
            UserOverviewDateVo nowDayData = getDataByDate(DateUtil.date().toString("yyyy-MM-dd"));
            UserOverviewDateVo response = new UserOverviewDateVo();
            BeanUtil.copyProperties(nowDayData, response);
            responsesList.add(response);
            return responsesList;
        }
        if (Constants.SEARCH_DATE_YESTERDAY.equals(dateLimit)) {
            // 获取昨天的数据
            DateTime yesterday = DateUtil.yesterday();
            String yesterdayStr = yesterday.toString("yyyy-MM-dd");
            UserOverviewDateVo yesterdayData = getDataByDate(yesterdayStr);
            UserOverviewDateVo response = new UserOverviewDateVo();
            BeanUtil.copyProperties(yesterdayData, response);
            responsesList.add(response);
            return responsesList;
        }
        // 时间段数据查询(包含7天、30天、周、月、年)
        if (Constants.SEARCH_DATE_LATELY_7.equals(dateLimit)) {// 7天
            // 分别获取今天、前6天的数据，数据相加
            DateTime nowDate = DateUtil.date();
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -6).toString("yyyy-MM-dd");
            List<String> rangeDateList = getRangeDateList(beforeSevenDateStr, nowDate.toString("yyyy-MM-dd"));
            rangeDateList.forEach(e -> {
                UserOverviewDateVo dataByDate = getDataByDate(e);
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(dataByDate, response);
                responsesList.add(response);
            });
            return responsesList;
        }
        if (Constants.SEARCH_DATE_LATELY_30.equals(dateLimit)) {// 30天
            DateTime nowDate = DateUtil.date();
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -29).toString("yyyy-MM-dd");
            List<String> rangeDateList = getRangeDateList(beforeSevenDateStr, nowDate.toString("yyyy-MM-dd"));
            rangeDateList.forEach(e -> {
                UserOverviewDateVo dataByDate = getDataByDate(e);
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(dataByDate, response);
                responsesList.add(response);
            });
            return responsesList;
        }
        if (Constants.SEARCH_DATE_WEEK.equals(dateLimit)) {// 周
            // 判断今天是否是本周第一天
            int dayOfWeek = DateUtil.thisDayOfWeek();
            DateTime nowDate = DateUtil.date();
            if (dayOfWeek == 2) {// 周一
                UserOverviewDateVo nowDayData = getDataByDate(nowDate.toString("yyyy-MM-dd"));
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(nowDayData, response);
                responsesList.add(response);
                return responsesList;
            } else if (dayOfWeek == 3) {// 周二
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                List<String> rangeDateList = getRangeDateList(yesterdayStr, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            } else {
                // 获取周一到现在的数据
                String weekStartDateStr = DateUtil.beginOfWeek(nowDate).toString("yyyy-MM-dd");
                List<String> rangeDateList = getRangeDateList(weekStartDateStr, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            }
        }
        if (Constants.SEARCH_DATE_MONTH.equals(dateLimit)) {// 月
            // 判断今天是否是本月第一天
            int dayOfMonth = DateUtil.thisDayOfMonth();
            DateTime nowDate = DateUtil.date();
            if (dayOfMonth == 1) {// 一号
                UserOverviewDateVo nowDayData = getDataByDate(nowDate.toString("yyyy-MM-dd"));
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(nowDayData, response);
                responsesList.add(response);
                return responsesList;
            } else if (dayOfMonth == 2) {// 二号
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                List<String> rangeDateList = getRangeDateList(yesterdayStr, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            } else {
                // 获取月初到现在的数据
                String monthStartDateStr = DateUtil.beginOfMonth(nowDate).toString("yyyy-MM-dd");
                List<String> rangeDateList = getRangeDateList(monthStartDateStr, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            }
        }
        if (Constants.SEARCH_DATE_YEAR.equals(dateLimit)) {// 年
            // 判断今天是否是本年第一天
            DateTime nowDate = DateUtil.date();
            // 获取当年的开始日期
            String beginOfYear = DateUtil.beginOfYear(nowDate).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            if (beginOfYear.equals(nowDate.toString("yyyy-MM-dd"))) {// 第一天
                UserOverviewDateVo nowDayData = getDataByDate(nowDate.toString("yyyy-MM-dd"));
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(nowDayData, response);
                responsesList.add(response);
                return responsesList;
            } else if (beginOfYear.equals(yesterdayStr)) {// 第二天
                List<String> rangeDateList = getRangeDateList(yesterdayStr, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            } else {
                List<String> rangeDateList = getRangeDateList(beginOfYear, nowDate.toString("yyyy-MM-dd"));
                rangeDateList.forEach(e -> {
                    UserOverviewDateVo dataByDate = getDataByDate(e);
                    UserOverviewDateVo response = new UserOverviewDateVo();
                    BeanUtil.copyProperties(dataByDate, response);
                    responsesList.add(response);
                });
                return responsesList;
            }
        }
        // 自定义时间,切割时间
        String[] split = dateLimit.split(",");
        if (split.length < 2) {
            throw new YshopException("请选择正确的时间范围");
        }
        DateTime startDate = DateUtil.parseDate(split[0]);
        DateTime endDate = DateUtil.parseDate(split[1]);
        // 是否是同一天
        if (DateUtil.isSameDay(startDate, endDate)) {
            String dateStr = startDate.toString("yyyy-MM-dd");
            // 判断时间是否是今天
            if (DateUtil.isSameDay(startDate, DateUtil.date())) {
                UserOverviewDateVo nowDayData = getDataByDate(DateUtil.date().toString("yyyy-MM-dd"));
                UserOverviewDateVo response = new UserOverviewDateVo();
                BeanUtil.copyProperties(nowDayData, response);
                responsesList.add(response);
                return responsesList;
            }
            // 不是今天
            UserOverviewDateVo dayData = getDataByDate(dateStr);
            UserOverviewDateVo response = new UserOverviewDateVo();
            BeanUtil.copyProperties(dayData, response);
            responsesList.add(response);
            return responsesList;
        }
        // 判断开始时间是否大于结束时间
        if (startDate.compareTo(endDate) >= 0) {
            throw new YshopException("请选择正确的时间范围");
        }
        // 获取两个日期间隔了多少天
        List<String> rangeDateList = getRangeDateList(startDate.toString("yyyy-MM-dd"), endDate.toString("yyyy-MM-dd"));
        rangeDateList.forEach(e -> {
            UserOverviewDateVo dataByDate = getDataByDate(e);
            UserOverviewDateVo response = new UserOverviewDateVo();
            BeanUtil.copyProperties(dataByDate, response);
            responsesList.add(response);
        });
        return responsesList;
    }

    /**
     * 根据日期获取数据
     * @param date 日期
     * @return UserOverviewResponse
     */
    private UserOverviewDateVo getDataByDate(String date) {
        // 注册用户数
        Integer registerNum = userService.getRegisterNumByDate(date);
        // 浏览量
        // Integer pageviews = userVisitRecordService.getPageviewsByDate(date);
        // 活跃用户数
        // Integer activeUserNum = userVisitRecordService.getActiveUserNumByDate(date);
        // 下单用户数
        Integer orderUserNum = storeOrderService.getOrderUserNumByDate(date);
        // 充值用户数
        Integer rechargeUserNum = userRechargeService.getRechargeUserNumByDate(date);
        // 成交用户数(下单且支付)
        Integer orderPayUserNum = storeOrderService.getOrderPayUserNumByDate(date);
        // 成交金额
        BigDecimal payOrderAmount = storeOrderService.getPayOrderAmountByDate(date);
        // 客单价
        BigDecimal customerPrice = commonCustomerPrice(payOrderAmount, orderPayUserNum);

        UserOverviewDateVo response = new UserOverviewDateVo();
        response.setRegisterNum(registerNum);
        // response.setPageviews(pageviews);
        // response.setActiveUserNum(activeUserNum);
        response.setOrderUserNum(orderUserNum);
        response.setRechargeUserNum(rechargeUserNum);
        response.setOrderPayUserNum(orderPayUserNum);
        response.setPayOrderAmount(payOrderAmount);
        response.setCustomerPrice(customerPrice);
        return response;
    }

    /**
     * 客单价计算
     * @param amount 支付总金额
     * @param peopleNum 成交用户数（去重）
     * @return BigDecimal
     */
    private BigDecimal commonCustomerPrice(BigDecimal amount, Integer peopleNum) {
        if (peopleNum.equals(0)) {
            return BigDecimal.ZERO;
        }
        if (BigDecimal.ZERO.compareTo(amount) == 0) {
            return BigDecimal.ZERO;
        }
        return amount.divide(BigDecimal.valueOf(peopleNum), 2, RoundingMode.HALF_UP);
    }

    /**
     * 获取时间区间列表
     */
    private List<String> getRangeDateList(String startDate, String endDate) {
        List<String> dateList = CollUtil.newArrayList();
        if (startDate.equals(endDate)) {
            dateList.add(startDate);
            return dateList;
        }
        List<DateTime> dateTimeList = DateUtil.rangeToList(DateUtil.parse(startDate), DateUtil.parse(endDate), DateField.DAY_OF_YEAR);
        dateTimeList.forEach(e -> {
            dateList.add(e.toString("yyyy-MM-dd"));
        });
        return dateList;
    }

    @Override
    public List<UserChannelDataVo> getChannelData() {
        List<YxUser> userList = userService.getChannelData();
        return userList.stream().map(data -> {
            UserChannelDataVo channelDataVo = new UserChannelDataVo();
            channelDataVo.setChannel(data.getUserType());
            channelDataVo.setNum(data.getPayCount());
            return channelDataVo;
        }).collect(Collectors.toList());
    }

    @Override
    public PageResult<ProductRankingVo> getRanking(ProductDayRecordQueryCriteria criteria, Pageable pageable) {
        PageResult<ProductDayRecordDto> ranking = productDayRecordService.getRanking(criteria, pageable);
        if (CollUtil.isEmpty(ranking.getContent())) {
            return null;
        }
        List<ProductRankingVo> list = CollUtil.newArrayList();
        List<ProductRankingVo> productDayRecordDtos = generator.convert(ranking.getContent(), ProductRankingVo.class);
        int sort = 1;
        for (ProductDayRecordDto record : ranking.getContent()) {
            YxStoreProduct product = storeProductService.getById(record.getProductId());
            ProductRankingVo response = new ProductRankingVo();
            BeanUtils.copyProperties(record, response);
            response.setSalesNum(record.getOrderProductNum());
            response.setSalesAmount(record.getOrderSuccessProductFee());
            response.setSort(sort);
            response.setProName(product.getStoreName());
            response.setImage(product.getImage());
            list.add(response);
            sort ++;
        }
        PageInfo<ProductDayRecordDto> page = new PageInfo<>(ranking.getContent());
        return generator.convertPageInfo(copyPageInfo(page, list), ProductRankingVo.class);
    }

    @Override
    public List<ShoppingProductDayRecord> getTrendDataByDate(String dateLimit) {
        String startDateStr;
        String endDateStr;

        // 时间段数据查询(包含7天、30天、周、月、年)
        if (Constants.SEARCH_DATE_LATELY_7.equals(dateLimit)) {// 7天
            DateTime nowDate = DateUtil.date();
            startDateStr = DateUtil.offsetDay(nowDate, -7).toString("yyyy-MM-dd");
            endDateStr = DateUtil.offsetDay(nowDate, -1).toString("yyyy-MM-dd");
            return shoppingProductDayRecordService.findTrendDataOfBetween(startDateStr, endDateStr);
        }
        if (Constants.SEARCH_DATE_LATELY_30.equals(dateLimit)) {// 30天
            DateTime nowDate = DateUtil.date();
            startDateStr = DateUtil.offsetDay(nowDate, -30).toString("yyyy-MM-dd");
            endDateStr = DateUtil.offsetDay(nowDate, -1).toString("yyyy-MM-dd");
            return shoppingProductDayRecordService.findTrendDataOfBetween(startDateStr, endDateStr);
        }

        // 自定义时间,切割时间
        String[] split = dateLimit.split(",");
        if (split.length < 2) {
            throw new YshopException("请选择正确的时间范围");
        }
        DateTime startDate = DateUtil.parseDate(split[0]);
        DateTime endDate = DateUtil.parseDate(split[1]);
        // 是否是同一天
        if (DateUtil.isSameDay(startDate, endDate)) {
            throw new YshopException("请选择正确的时间范围");
        }
        // 判断开始时间是否大于结束时间
        if (startDate.compareTo(endDate) >= 0) {
            throw new YshopException("请选择正确的时间范围");
        }
        startDateStr = startDate.toString("yyyy-MM-dd");
        endDateStr = endDate.toString("yyyy-MM-dd");

        return shoppingProductDayRecordService.findTrendDataOfBetween(startDateStr, endDateStr);
    }

    @Override
    public ShoppingProductDataVo getProductDayDataByDate(String dateLimit) {
        if (StrUtil.isBlank(dateLimit)) {
            throw new YshopException("日期参数不能为空");
        }
        // 判断时间类型
        if (Constants.SEARCH_DATE_DAY.equals(dateLimit)) {
            // 获取今天的数据(所有数据现查)
            ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
            // 获取昨天的数据
            DateTime yesterday = DateUtil.yesterday();
            String yesterdayStr = yesterday.toString("yyyy-MM-dd");
            ShoppingProductDayRecord yesterdayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(nowDayData, yesterdayData);
        }
        if (Constants.SEARCH_DATE_YESTERDAY.equals(dateLimit)) {
            // 获取昨天的数据
            DateTime yesterday = DateUtil.yesterday();
            String yesterdayStr = yesterday.toString("yyyy-MM-dd");
            ShoppingProductDayRecord yesterDayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
            // 获取更前一天的数据
            String beforeDay = DateUtil.offsetDay(yesterday, -1).toString("yyyy-MM-dd");
            ShoppingProductDayRecord beforeDayDta = shoppingProductDayRecordService.getByDate(beforeDay);
            // 计算环比，返回对象
            return getCommonProductDataVo(yesterDayData, beforeDayDta);
        }
        // 时间段数据查询(包含7天、30天、周、月、年)
        if (Constants.SEARCH_DATE_LATELY_7.equals(dateLimit)) {// 7天
            // 分别获取今天、前6天的数据，数据相加
            DateTime nowDate = DateUtil.date();
            // 获取今天的数据(所有数据现查)
            ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
            // 获取往前推七天的日期跟昨天的日期
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -6).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate = shoppingProductDayRecordService.getByTimeInterval(beforeSevenDateStr, yesterdayStr);
            intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
            intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
            intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
            intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
            intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
            intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());

            // 获取前14天-前8天这个区间的数据
            String beforeFourteenDateStr = DateUtil.offsetDay(nowDate, -13).toString("yyyy-MM-dd");
            String beforeEightDateStr = DateUtil.offsetDay(nowDate, -7).toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeFourteenDateStr, beforeEightDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_LATELY_30.equals(dateLimit)) {// 30天
            DateTime nowDate = DateUtil.date();
            // 获取今天的数据(所有数据现查)
            ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
            // 获取往前推30天的日期跟昨天的日期
            String beforeSevenDateStr = DateUtil.offsetDay(nowDate, -29).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate = shoppingProductDayRecordService.getByTimeInterval(beforeSevenDateStr, yesterdayStr);
            intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
            intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
            intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
            intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
            intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
            intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());

            // 获取前14天-前8天这个区间的数据
            String beforeFourteenDateStr = DateUtil.offsetDay(nowDate, -59).toString("yyyy-MM-dd");
            String beforeEightDateStr = DateUtil.offsetDay(nowDate, -30).toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeFourteenDateStr, beforeEightDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_WEEK.equals(dateLimit)) {// 周
            // 判断今天是否是本周第一天
            int dayOfWeek = DateUtil.thisDayOfWeek();
            DateTime nowDate = DateUtil.date();
            ShoppingProductDayRecord intervalDate = new ShoppingProductDayRecord();
            if (dayOfWeek == 2) {// 周一
                // 获取今天的数据(所有数据现查)
                intervalDate = getShoppingProductNowDate();
            } else if (dayOfWeek == 3) {// 周二
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                ShoppingProductDayRecord yesterDayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
                intervalDate.setAddProductNum(yesterDayData.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(yesterDayData.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(yesterDayData.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(yesterDayData.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(yesterDayData.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(yesterDayData.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            } else {
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取周一到现在的数据
                String weekStartDateStr = DateUtil.beginOfWeek(nowDate).toString("yyyy-MM-dd");
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                intervalDate = shoppingProductDayRecordService.getByTimeInterval(weekStartDateStr, yesterdayStr);
                intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            }

            // 获取上一周的数据
            DateTime offsetWeek = DateUtil.offsetWeek(nowDate, -1);
            String beforeWeekStartDateStr = DateUtil.beginOfWeek(offsetWeek).toString("yyyy-MM-dd");
            String beforeWeekEndDateStr = DateUtil.endOfWeek(offsetWeek).toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeWeekStartDateStr, beforeWeekEndDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_MONTH.equals(dateLimit)) {// 月
            // 判断今天是否是本月第一天
            int dayOfMonth = DateUtil.thisDayOfMonth();
            DateTime nowDate = DateUtil.date();
            ShoppingProductDayRecord intervalDate = new ShoppingProductDayRecord();
            if (dayOfMonth == 1) {// 一号
                // 获取今天的数据(所有数据现查)
                intervalDate = getShoppingProductNowDate();
            } else if (dayOfMonth == 2) {// 二号
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取昨天的数据
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                ShoppingProductDayRecord yesterDayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
                intervalDate.setAddProductNum(yesterDayData.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(yesterDayData.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(yesterDayData.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(yesterDayData.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(yesterDayData.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(yesterDayData.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            } else {
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取月初到现在的数据
                String monthStartDateStr = DateUtil.beginOfMonth(nowDate).toString("yyyy-MM-dd");
                String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
                intervalDate = shoppingProductDayRecordService.getByTimeInterval(monthStartDateStr, yesterdayStr);
                intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            }

            // 获取上一月的数据
            DateTime offsetMonth = DateUtil.offsetMonth(nowDate, -1);
            String beforeMonthStartDateStr = DateUtil.beginOfMonth(offsetMonth).toString("yyyy-MM-dd");
            String beforeMonthEndDateStr = DateUtil.endOfMonth(offsetMonth).toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeMonthStartDateStr, beforeMonthEndDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(intervalDate, intervalDate2);
        }
        if (Constants.SEARCH_DATE_YEAR.equals(dateLimit)) {// 年
            // 判断今天是否是本年第一天
            DateTime nowDate = DateUtil.date();
            ShoppingProductDayRecord intervalDate = new ShoppingProductDayRecord();
            // 获取当年的开始日期
            String beginOfYear = DateUtil.beginOfYear(nowDate).toString("yyyy-MM-dd");
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            if (beginOfYear.equals(nowDate.toString("yyyy-MM-dd"))) {// 第一天
                // 获取今天的数据(所有数据现查)
                intervalDate = getShoppingProductNowDate();
            } else if (beginOfYear.equals(yesterdayStr)) {// 第二天
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取昨天的数据
                ShoppingProductDayRecord yesterDayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
                intervalDate.setAddProductNum(yesterDayData.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(yesterDayData.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(yesterDayData.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(yesterDayData.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(yesterDayData.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(yesterDayData.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            } else {
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取年初到现在的数据
                intervalDate = shoppingProductDayRecordService.getByTimeInterval(beginOfYear, yesterdayStr);
                intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
                intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
                intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
                intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
                intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
                intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
            }

            // 获取上一年的数据

            DateTime offsetYear = DateUtil.offsetDay(DateUtil.beginOfYear(nowDate), -1);
            String beforeYearStartDateStr = DateUtil.beginOfYear(offsetYear).toString("yyyy-MM-dd");
            String beforeYearEndDateStr = DateUtil.endOfYear(offsetYear).toString("yyyy-MM-dd");
            ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeYearStartDateStr, beforeYearEndDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(intervalDate, intervalDate2);
        }
        // 自定义时间,切割时间
        String[] split = dateLimit.split(",");
        if (split.length < 2) {
            throw new YshopException("请选择正确的时间范围");
        }
        DateTime startDate = DateUtil.parseDate(split[0]);
        DateTime endDate = DateUtil.parseDate(split[1]);
        // 是否是同一天
        if (DateUtil.isSameDay(startDate, endDate)) {
            String dateStr = startDate.toString("yyyy-MM-dd");
            // 判断时间是否是今天
            if (DateUtil.isSameDay(startDate, DateUtil.date())) {
                // 获取今天的数据(所有数据现查)
                ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
                // 获取昨天的数据
                DateTime yesterday = DateUtil.yesterday();
                String yesterdayStr = yesterday.toString("yyyy-MM-dd");
                ShoppingProductDayRecord yesterdayData = shoppingProductDayRecordService.getByDate(yesterdayStr);
                // 计算环比，返回对象
                return getCommonProductDataVo(nowDayData, yesterdayData);
            }
            // 不是今天
            ShoppingProductDayRecord dayData = shoppingProductDayRecordService.getByDate(dateStr);
            String beforeDateStr = DateUtil.offsetDay(startDate, -1).toString("yyyy-MM-dd");
            ShoppingProductDayRecord beforeDayData = shoppingProductDayRecordService.getByDate(beforeDateStr);
            // 计算环比，返回对象
            return getCommonProductDataVo(dayData, beforeDayData);
        }
        // 判断开始时间是否大于结束时间
        if (startDate.compareTo(endDate) >= 0) {
            throw new YshopException("请选择正确的时间范围");
        }
        // 获取两个日期间隔了多少天
        long between = DateUtil.between(startDate, endDate, DateUnit.DAY);
        ShoppingProductDayRecord intervalDate = new ShoppingProductDayRecord();
        // 判断结束时间是否是今天
        if (DateUtil.isSameDay(startDate, DateUtil.date())) {
            // 获取今天的数据(所有数据现查)
            ShoppingProductDayRecord nowDayData = getShoppingProductNowDate();
            String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
            intervalDate = shoppingProductDayRecordService.getByTimeInterval(startDate.toString("yyyy-MM-dd"), yesterdayStr);
            intervalDate.setAddProductNum(intervalDate.getAddProductNum() + nowDayData.getAddProductNum());
            intervalDate.setPageView(intervalDate.getPageView() + nowDayData.getPageView());
            intervalDate.setCollectNum(intervalDate.getCollectNum() + nowDayData.getCollectNum());
            intervalDate.setAddCartNum(intervalDate.getAddCartNum() + nowDayData.getAddCartNum());
            intervalDate.setOrderProductNum(intervalDate.getOrderProductNum() + nowDayData.getOrderProductNum());
            intervalDate.setOrderSuccessProductNum(intervalDate.getOrderSuccessProductNum() + nowDayData.getOrderSuccessProductNum());
        } else {
            intervalDate = shoppingProductDayRecordService.getByTimeInterval(startDate.toString("yyyy-MM-dd"), endDate.toString("yyyy-MM-dd"));
        }
        // 获取前一个区间的数据
        String beforeDateStr = DateUtil.offsetDay(startDate, -((int) between + 1)).toString("yyyy-MM-dd");
        String beforeEndDateStr = DateUtil.offsetDay(startDate, -1).toString("yyyy-MM-dd");
        ShoppingProductDayRecord intervalDate2 = shoppingProductDayRecordService.getByTimeInterval(beforeDateStr, beforeEndDateStr);
        // 计算环比，返回对象
        return getCommonProductDataVo(intervalDate, intervalDate2);
    }

    @Override
    public TradeDataVo getTradeDataByDate() {
        TradeDataVo response = new TradeDataVo();

        DateTime date = DateUtil.date();
        String nowDateStr = date.toString("yyyy-MM-dd");
        // 今天订单数量
        Integer todayOrderNum = storeOrderService.getOrderNumByDate(nowDateStr);
        response.setTodayOrderNum(todayOrderNum);

        // 昨日订单数量
        // 昨日交易金额
        String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
        TradingDayRecord yesterdayRecord = tradingDayRecordService.getByDate(yesterdayStr);
        String beforeDayStr = DateUtil.offsetDay(date, -2).toString("yyyy-MM-dd");
        TradingDayRecord beforeDayRecord = tradingDayRecordService.getByDate(beforeDayStr);
        response.setYesterdayOrderNum(yesterdayRecord.getProductOrderNum());
        response.setYesterdayOrderSales(yesterdayRecord.getProductOrderPayFee());
        response.setYesterdayOrderNumRatio(calculateTradeRatio(yesterdayRecord.getProductOrderNum(), beforeDayRecord.getProductOrderNum()));
        response.setYesterdayOrderSalesRatio(calculateRatio(yesterdayRecord.getProductOrderPayFee(), beforeDayRecord.getProductOrderPayFee()));
        // 本月交易数量
        // 本月交易金额
        // 获取本月的开始时间
        DateTime monthStartDate = DateUtil.beginOfMonth(date);
        String monthStartDateStr = monthStartDate.toString("yyyy-MM-dd");
        String monthEndDateStr = DateUtil.endOfMonth(date).toString("yyyy-MM-dd");
        TradingDayRecord monthDateRecord = tradingDayRecordService.getByTimeInterval(monthStartDateStr, monthEndDateStr);
        DateTime beforeMonthEndDate = DateUtil.offsetDay(monthStartDate, -1);
        String beforeMonthStartDateStr = DateUtil.beginOfMonth(beforeMonthEndDate).toString("yyyy-MM-dd");
        String beforeMonthEndDateStr = beforeMonthEndDate.toString("yyyy-MM-dd");
        TradingDayRecord beforeMonthDateRecord = tradingDayRecordService.getByTimeInterval(beforeMonthStartDateStr, beforeMonthEndDateStr);
        response.setMonthOrderNum(monthDateRecord.getProductOrderNum());
        response.setMonthOrderSales(monthDateRecord.getProductOrderPayFee());
        response.setMonthOrderNumRatio(calculateTradeRatio(monthDateRecord.getProductOrderNum(), beforeMonthDateRecord.getProductOrderNum()));
        response.setMonthOrderSalesRatio(calculateTradeRatio(monthDateRecord.getProductOrderNum(), beforeMonthDateRecord.getProductOrderNum()));
        return response;
    }

    @Override
    public UserTotalVo getUserTotal() {
        Integer totalUserNum = userService.getTotalNum();
        Integer totalRechargePeople = userRechargeService.getTotalPeople();
        BigDecimal totalRechargeAmount = userRechargeService.getTotalPrice();
        BigDecimal totalAmount = storeOrderService.getOrderTotalPrice();

        UserTotalVo response = new UserTotalVo();
        response.setUserNum(totalUserNum);
        response.setRechargePeopleNum(totalRechargePeople);
        response.setRechargeTotalAmount(totalRechargeAmount);
        response.setConsumptionAmount(totalAmount);
        return response;
    }

    /**
     * 计算环比
     * @param data 数值
     * @param beforeData 上一期数值
     * @return 环比率
     * （本期数 - 上期数）/上期数量*100%
     */
    private String calculateTradeRatio(Integer data, Integer beforeData) {
        if (data.equals(0)) {
            return "0%";
        }
        if (beforeData.equals(0)) {
            return "100%";
        }
        BigDecimal bigDecimal = new BigDecimal(data);
        BigDecimal beforeBigDecimal = new BigDecimal(beforeData);
        BigDecimal ratio = bigDecimal.subtract(beforeBigDecimal).divide(beforeBigDecimal, 2, BigDecimal.ROUND_HALF_UP);
        int intValue = ratio.multiply(BigDecimal.TEN).multiply(BigDecimal.TEN).intValue();
        return intValue + "%";
    }

    /**
     * 计算环比，返回响应对象
     * @param dataRecord 数据记录
     * @param beforeDataRecord 上一期数据记录
     * @return ShoppingProductDataResponse
     */
    private ShoppingProductDataVo getCommonProductDataVo(ShoppingProductDayRecord dataRecord, ShoppingProductDayRecord beforeDataRecord) {
        ShoppingProductDataVo dataResponse = new ShoppingProductDataVo();
        // 新增量
        dataResponse.setNewProductNum(dataRecord.getAddProductNum());
        dataResponse.setNewProductNumRatio(calculateProductNumRatio(dataRecord.getAddProductNum(), beforeDataRecord.getAddProductNum()));

        // 浏览量
        dataResponse.setPageView(dataRecord.getPageView());
        dataResponse.setPageViewRatio(calculateProductNumRatio(dataRecord.getPageView(), beforeDataRecord.getPageView()));

        // 收藏数
        dataResponse.setCollectNum(dataRecord.getCollectNum());
        dataResponse.setCollectNumRatio(calculateProductNumRatio(dataRecord.getCollectNum(), beforeDataRecord.getCollectNum()));

        // 加购数
        dataResponse.setAddCartNum(dataRecord.getAddCartNum());
        dataResponse.setAddCartNumRatio(calculateProductNumRatio(dataRecord.getAddCartNum(), beforeDataRecord.getAddCartNum()));

        // 交易总件数
        dataResponse.setOrderProductNum(dataRecord.getOrderProductNum());
        dataResponse.setOrderProductNumRatio(calculateProductNumRatio(dataRecord.getOrderProductNum(), beforeDataRecord.getOrderProductNum()));

        // 交易成功件数
        dataResponse.setOrderSuccessProductNum(dataRecord.getOrderSuccessProductNum());
        dataResponse.setOrderSuccessProductNumRatio(calculateProductNumRatio(dataRecord.getOrderSuccessProductNum(), beforeDataRecord.getOrderSuccessProductNum()));

        return dataResponse;
    }

    /**
     * 计算环比
     * @param data 数值
     * @param beforeData 上一期数值
     * @return 环比率
     * （本期数 - 上期数）/上期数量*100%
     */
    private String calculateProductNumRatio(Integer data, Integer beforeData) {
        if (data.equals(0)) {
            return "0%";
        }
        if (beforeData.equals(0)) {
            return "100%";
        }
        BigDecimal bigDecimal = new BigDecimal(data);
        BigDecimal beforeBigDecimal = new BigDecimal(beforeData);
        BigDecimal ratio = bigDecimal.subtract(beforeBigDecimal).divide(beforeBigDecimal, 2, BigDecimal.ROUND_HALF_UP);
        int intValue = ratio.multiply(BigDecimal.TEN).multiply(BigDecimal.TEN).intValue();
        return intValue + "%";
    }

    /**
     * 获取今日商品（商城维度）数据
     */
    private ShoppingProductDayRecord getShoppingProductNowDate() {
        String todayStr = DateUtil.date().toString("yyyy-MM-dd");
        // 商品新增量
        Integer newProductNum = storeProductService.getNewProductByDate(todayStr);

        // 浏览量
        int pageViewNum = 0;
        Object pageViewObject = redisUtil.get(CacheConstants.PRO_PAGE_VIEW_KEY + todayStr);
        if (ObjectUtil.isNotNull(pageViewObject)) {
            pageViewNum = (Integer) pageViewObject;
        }

        // 收藏量
        Integer collectNum = productRelationService.getCountByDate(todayStr);

        // 加购量
        int addCartNum = 0;
        Object addCartObject = redisUtil.get(CacheConstants.PRO_ADD_CART_KEY + todayStr);
        if (ObjectUtil.isNotNull(addCartObject)) {
            addCartNum = (Integer) addCartObject;
        }

        // 交易总件数
        Integer orderProductNum = storeOrderService.getOrderProductNumByDate(todayStr);

        // 交易成功件数
        Integer orderSuccessProductNum = storeOrderService.getOrderSuccessProductNumByDate(todayStr);

        ShoppingProductDayRecord shoppingProductDayRecord = new ShoppingProductDayRecord();
        shoppingProductDayRecord.setDate(todayStr);
        shoppingProductDayRecord.setAddProductNum(newProductNum);
        shoppingProductDayRecord.setPageView(pageViewNum);
        shoppingProductDayRecord.setCollectNum(collectNum);
        shoppingProductDayRecord.setAddCartNum(addCartNum);
        shoppingProductDayRecord.setOrderProductNum(orderProductNum);
        shoppingProductDayRecord.setOrderSuccessProductNum(orderSuccessProductNum);
        return shoppingProductDayRecord;
    }

    @Override
    public void autoStatistics() {
        // 获取昨天的日期
        String yesterdayStr = DateUtil.yesterday().toString("yyyy-MM-dd");
        // 商品新增量
        Integer newProductNum = storeProductService.getNewProductByDate(yesterdayStr);
        // 浏览量
        int pageViewNum = 0;
        Object pageViewObject = redisUtil.get(CacheConstants.PRO_PAGE_VIEW_KEY + yesterdayStr);
        if (ObjectUtil.isNotNull(pageViewObject)) {
            pageViewNum = (Integer) pageViewObject;
        }

        // 收藏量
        Integer collectNum = storeProductRelationService.getCountByDate(yesterdayStr);

        // 加购量
        int addCartNum = 0;
        Object addCartObject = redisUtil.get(CacheConstants.PRO_ADD_CART_KEY + yesterdayStr);
        if (ObjectUtil.isNotNull(addCartObject)) {
            addCartNum = (Integer) addCartObject;
        }
        // 交易总件数
        Integer orderProductNum = storeOrderService.getOrderProductNumByDate(yesterdayStr);

        // 交易成功件数
        Integer orderSuccessProductNum = storeOrderService.getOrderSuccessProductNumByDate(yesterdayStr);

        // 保存商品统计数据（商城每日）
        ShoppingProductDayRecord shoppingProductDayRecord = new ShoppingProductDayRecord();
        shoppingProductDayRecord.setDate(yesterdayStr);
        shoppingProductDayRecord.setAddProductNum(newProductNum);
        shoppingProductDayRecord.setPageView(pageViewNum);
        shoppingProductDayRecord.setCollectNum(collectNum);
        shoppingProductDayRecord.setAddCartNum(addCartNum);
        shoppingProductDayRecord.setOrderProductNum(orderProductNum);
        shoppingProductDayRecord.setOrderSuccessProductNum(orderSuccessProductNum);

        // 获取所有未删除的商品
        List<YxStoreProduct> allProduct = storeProductService.lambdaQuery()
                .list();
        List<ProductDayRecord> productDayRecordList = allProduct.stream().map(e -> {
            ProductDayRecord productDayRecord = new ProductDayRecord();
            productDayRecord.setProductId(e.getId());
            productDayRecord.setDate(yesterdayStr);
            return productDayRecord;
        }).collect(Collectors.toList());

        productDayRecordList.forEach(e -> {
            // 浏览量
            int pageViewDetailNum = 0;
            Object pageViewObject1 = redisUtil.get(StrUtil.format(CacheConstants.PRO_PRO_PAGE_VIEW_KEY, yesterdayStr, e.getProductId()));
            if (ObjectUtil.isNotNull(pageViewObject1)) {
                pageViewDetailNum = (Integer) pageViewObject1;
            }
            e.setPageView(pageViewDetailNum);
            // 收藏量
            Integer collectDetailNum = storeProductRelationService.getCountByDateAndProId(yesterdayStr, e.getProductId());
            e.setCollectNum(collectDetailNum);
            // 加购件数
            int addCartDetailNum = 0;
            Object addCartObject1 = redisUtil.get(StrUtil.format(CacheConstants.PRO_PRO_ADD_CART_KEY, yesterdayStr, e.getProductId()));
            if (ObjectUtil.isNotNull(addCartObject1)) {
                addCartDetailNum = (Integer) addCartObject1;
            }
            e.setAddCartNum(addCartDetailNum);
            // 销量
            e.setOrderProductNum(storeOrderCartInfoService.getSalesNumByDateAndProductId(yesterdayStr, e.getProductId()));
            // 销售额
            e.setOrderSuccessProductFee(storeOrderCartInfoService.getSalesByDateAndProductId(yesterdayStr, e.getProductId()));
        });

        // 订单数量
        Integer orderNum = storeOrderService.getOrderNumByDate(yesterdayStr);

        // 订单支付数量
        Integer payOrderNum = storeOrderService.getPayOrderNumByDate(yesterdayStr);

        // 订单支付金额(是否包含余额支付金额)
        BigDecimal payOrderAmount = storeOrderService.getPayOrderAmountByDate(yesterdayStr);

        // 订单退款数量
        Integer refundOrderNum = storeOrderStatusService.getRefundOrderNumByDate(yesterdayStr);

        // 订单退款金额
        BigDecimal refundOrderAmount = storeOrderStatusService.getRefundOrderAmountByDate(yesterdayStr);

        // 充值订单数量
        Integer rechargeOrderNum = userRechargeService.getRechargeOrderNumByDate(yesterdayStr);

        // 充值订单金额
        BigDecimal rechargeOrderAmount = userRechargeService.getRechargeOrderAmountByDate(yesterdayStr);

        // 余额支付金额
        BigDecimal yuePayOrderAmount = storeOrderService.getYuePayOrderAmountByDate(yesterdayStr);

        // 支付佣金金额（用户确认到账佣金）
        BigDecimal brokerageAmount = userBillService.getBrokerageAmountByDate(yesterdayStr);

        TradingDayRecord tradingDayRecord = new TradingDayRecord();
        tradingDayRecord.setDate(yesterdayStr);
        tradingDayRecord.setProductOrderNum(orderNum);
        tradingDayRecord.setProductOrderPayNum(payOrderNum);
        tradingDayRecord.setProductOrderPayFee(payOrderAmount);
        tradingDayRecord.setProductOrderRefundNum(refundOrderNum);
        tradingDayRecord.setProductOrderRefundFee(refundOrderAmount);
        tradingDayRecord.setRechargeOrderNum(rechargeOrderNum);
        tradingDayRecord.setRechargeOrderFee(rechargeOrderAmount);
        tradingDayRecord.setBalancePayFee(yuePayOrderAmount);
        tradingDayRecord.setBrokerageFee(brokerageAmount);

        Boolean execute = transactionTemplate.execute(e -> {
            shoppingProductDayRecordService.save(shoppingProductDayRecord);
            productDayRecordService.saveBatch(productDayRecordList, 100);
            tradingDayRecordService.save(tradingDayRecord);
            return Boolean.TRUE;
        });
        if (Boolean.FALSE.equals(execute)) {
            log.error("每日统计任务保存数据库失败");
            throw new YshopException("每日统计任务保存数据库失败");
        }
        redisUtil.delete(CacheConstants.PRO_PAGE_VIEW_KEY + yesterdayStr);
        redisUtil.delete(CacheConstants.PRO_ADD_CART_KEY + yesterdayStr);
    }

    /**
     * 分页对象复制
     */
    public static <T> PageInfo<T> copyPageInfo(PageInfo<?> originPageInfo, List<T> list) {
        PageInfo<T> pageInfo = new PageInfo<>(list);
        pageInfo.setPages(originPageInfo.getPages());
        pageInfo.setPageNum(originPageInfo.getPageNum());
        pageInfo.setPageSize(originPageInfo.getPageSize());
        pageInfo.setTotal(originPageInfo.getTotal());
        pageInfo.setList(list);
        return pageInfo;
    }

    /**
     * 获取今日商品（商城维度）数据
     */
    private TradingDayRecord getTradeNowDate() {
        String todayStr = DateUtil.date().toString("yyyy-MM-dd");
        // 订单数量
        Integer orderNum = storeOrderService.getOrderNumByDate(todayStr);

        // 订单支付数量
        Integer payOrderNum = storeOrderService.getPayOrderNumByDate(todayStr);

        // 订单支付金额(是否包含余额支付金额)
        BigDecimal payOrderAmount = storeOrderService.getPayOrderAmountByDate(todayStr);

        // 订单退款数量
        Integer refundOrderNum = storeOrderStatusService.getRefundOrderNumByDate(todayStr);

        // 订单退款金额
        BigDecimal refundOrderAmount = storeOrderStatusService.getRefundOrderAmountByDate(todayStr);

        // 充值订单数量
        Integer rechargeOrderNum = userRechargeService.getRechargeOrderNumByDate(todayStr);

        // 充值订单金额
        BigDecimal rechargeOrderAmount = userRechargeService.getRechargeOrderAmountByDate(todayStr);

        // 余额支付金额
        BigDecimal yuePayOrderAmount = storeOrderService.getYuePayOrderAmountByDate(todayStr);

        // 支付佣金金额（用户确认到账佣金）
        BigDecimal brokerageAmount = userBillService.getBrokerageAmountByDate(todayStr);

        TradingDayRecord tradingDayRecord = new TradingDayRecord();
        tradingDayRecord.setDate(todayStr);
        tradingDayRecord.setProductOrderNum(orderNum);
        tradingDayRecord.setProductOrderPayNum(payOrderNum);
        tradingDayRecord.setProductOrderPayFee(payOrderAmount);
        tradingDayRecord.setProductOrderRefundNum(refundOrderNum);
        tradingDayRecord.setProductOrderRefundFee(refundOrderAmount);
        tradingDayRecord.setRechargeOrderNum(rechargeOrderNum);
        tradingDayRecord.setRechargeOrderFee(rechargeOrderAmount);
        tradingDayRecord.setBalancePayFee(yuePayOrderAmount);
        tradingDayRecord.setBrokerageFee(brokerageAmount);
        return tradingDayRecord;
    }


    /**
     * 计算环比，返回响应对象
     * @param dataRecord 数据记录
     * @param beforeDataRecord 上一期数据记录
     * @return ShoppingProductDataResponse
     */
    private TradingDataVo getCommonResponse(TradingDayRecord dataRecord, TradingDayRecord beforeDataRecord) {
        TradingDataVo tradingDataVo = new TradingDataVo();
        // 营业额
        tradingDataVo.setTurnover(dataRecord.getProductOrderPayFee().add(dataRecord.getRechargeOrderFee()));
        BigDecimal beforeTurnover = beforeDataRecord.getProductOrderPayFee().add(beforeDataRecord.getRechargeOrderFee());
        tradingDataVo.setTurnoverRatio(calculateRatio(tradingDataVo.getTurnover(), beforeTurnover));

        // 商品支付金额
        tradingDataVo.setProPayAmount(dataRecord.getProductOrderPayFee());
        tradingDataVo.setProPayAmountRatio(calculateRatio(dataRecord.getProductOrderPayFee(), beforeDataRecord.getProductOrderPayFee()));

        // 充值金额
        tradingDataVo.setRechargeAmount(dataRecord.getRechargeOrderFee());
        tradingDataVo.setRechargeAmountRatio(calculateRatio(dataRecord.getRechargeOrderFee(), beforeDataRecord.getRechargeOrderFee()));

        // 支出金额
        tradingDataVo.setPayoutAmount(dataRecord.getBalancePayFee().add(dataRecord.getBrokerageFee()).add(dataRecord.getProductOrderRefundFee()));
        BigDecimal beforePayoutAmount = beforeDataRecord.getBalancePayFee().add(beforeDataRecord.getBrokerageFee()).add(beforeDataRecord.getProductOrderRefundFee());
        tradingDataVo.setPayoutAmountRatio(calculateRatio(tradingDataVo.getPayoutAmount(), beforePayoutAmount));

        // 余额支付金额
        tradingDataVo.setBalanceAmount(dataRecord.getBalancePayFee());
        tradingDataVo.setBalanceAmountRatio(calculateRatio(dataRecord.getBalancePayFee(), beforeDataRecord.getBalancePayFee()));

        // 支付佣金金额
        tradingDataVo.setPayoutBrokerageAmount(dataRecord.getBrokerageFee());
        tradingDataVo.setPayoutBrokerageAmountRatio(calculateRatio(dataRecord.getBrokerageFee(), beforeDataRecord.getBrokerageFee()));

        // 商品退款金额
        tradingDataVo.setProRefundAmount(dataRecord.getProductOrderRefundFee());
        tradingDataVo.setProRefundAmountRatio(calculateRatio(dataRecord.getProductOrderRefundFee(), beforeDataRecord.getProductOrderRefundFee()));
        return tradingDataVo;
    }

    /**
     * 计算环比
     * @param data 数值
     * @param beforeData 上一期数值
     * @return 环比率
     * （本期数 - 上期数）/上期数量*100%
     */
    private String calculateRatio(BigDecimal data, BigDecimal beforeData) {
        if (BigDecimal.ZERO.compareTo(data) == 0) {
            return "0%";
        }
        if (BigDecimal.ZERO.compareTo(beforeData) == 0) {
            return "100%";
        }
        BigDecimal ratio = data.subtract(beforeData).divide(beforeData, 2, BigDecimal.ROUND_HALF_UP);
        int intValue = ratio.multiply(BigDecimal.TEN).multiply(BigDecimal.TEN).intValue();
        return intValue + "%";
    }

    /**
     * 获取区域列表(省份)
     * @return List
     */
    private List<String> getAreaList() {
        List<String> list = CollUtil.newArrayList();
        list.add("北京");
        list.add("上海");
        list.add("广东");
        list.add("天津");
        list.add("河北");
        list.add("山西");
        list.add("辽宁");
        list.add("内蒙古");
        list.add("吉林");
        list.add("黑龙江");
        list.add("江苏");
        list.add("浙江");
        list.add("安徽");
        list.add("福建");
        list.add("山东");
        list.add("江西");
        list.add("河南");
        list.add("湖北");
        list.add("广西");
        list.add("湖南");
        list.add("海南");
        list.add("重庆");
        list.add("贵州");
        list.add("四川");
        list.add("云南");
        list.add("西藏");
        list.add("陕西");
        list.add("青海");
        list.add("甘肃");
        list.add("宁夏");
        list.add("新疆");
        list.add("香港");
        list.add("澳门");
        list.add("台湾");
        return list;
    }
}
