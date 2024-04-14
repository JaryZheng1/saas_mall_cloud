/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.dashboard.service.impl;


import cn.hutool.core.util.ObjectUtil;
import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.dashboard.mapper.TradingDayRecordMapper;
import co.yixiang.mall.biz.service.admin.dashboard.service.TradingDayRecordService;
import co.yixiang.mall.common.dashboard.domain.TradingDayRecord;
import co.yixiang.mall.common.dashboard.dto.TradingDayRecordDto;
import co.yixiang.mall.common.dashboard.dto.TradingDayRecordQueryCriteria;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
// 默认不使用缓存
//import org.springframework.cache.annotation.CacheConfig;
//import org.springframework.cache.annotation.CacheEvict;
//import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
/**
* @author yshop
* @date 2022-12-11
*/
@Service
@AllArgsConstructor
//@CacheConfig(cacheNames = "tradingDayRecord")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class TradingDayRecordServiceImpl extends BaseServiceImpl<TradingDayRecordMapper, TradingDayRecord> implements TradingDayRecordService {

    private final IGenerator generator;

    @Override
    //@Cacheable
    public PageResult<TradingDayRecordDto> queryAll(TradingDayRecordQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<TradingDayRecord> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page, TradingDayRecordDto.class);
    }


    @Override
    //@Cacheable
    public List<TradingDayRecord> queryAll(TradingDayRecordQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(TradingDayRecord.class, criteria));
    }


    @Override
    public void download(List<TradingDayRecordDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TradingDayRecordDto tradingDayRecord : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("日期", tradingDayRecord.getDate());
            map.put("订单数量", tradingDayRecord.getProductOrderNum());
            map.put("订单支付数量", tradingDayRecord.getProductOrderPayNum());
            map.put("订单支付金额", tradingDayRecord.getProductOrderPayFee());
            map.put("订单退款数量", tradingDayRecord.getProductOrderRefundNum());
            map.put("订单退款金额", tradingDayRecord.getProductOrderRefundFee());
            map.put("充值订单数量", tradingDayRecord.getRechargeOrderNum());
            map.put("充值订单金额", tradingDayRecord.getRechargeOrderFee());
            map.put("余额支付金额", tradingDayRecord.getBalancePayFee());
            map.put("支付佣金金额（用户确认到账佣金）", tradingDayRecord.getBrokerageFee());
            map.put("租户ID", tradingDayRecord.getTenantId());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Override
    public TradingDayRecord getByDate(String date) {
        LambdaQueryWrapper<TradingDayRecord> lqw = Wrappers.lambdaQuery();
        lqw.eq(TradingDayRecord::getDate, date);
        TradingDayRecord record = baseMapper.selectOne(lqw);
        if (ObjectUtil.isEmpty(record)) {
            record = new TradingDayRecord();
            record.setDate(date);
            record.setProductOrderNum(0);
            record.setProductOrderPayNum(0);
            record.setProductOrderPayFee(BigDecimal.ZERO);
            record.setProductOrderRefundNum(0);
            record.setProductOrderRefundFee(BigDecimal.ZERO);
            record.setRechargeOrderNum(0);
            record.setRechargeOrderFee(BigDecimal.ZERO);
            record.setBalancePayFee(BigDecimal.ZERO);
            record.setBrokerageFee(BigDecimal.ZERO);
        }
        return record;
    }

    @Override
    public TradingDayRecord getByTimeInterval(String startDate, String endDate) {
        QueryWrapper<TradingDayRecord> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(sum(product_order_num),0) as product_order_num",
                "IFNULL(sum(product_order_pay_num),0) as product_order_pay_num",
                "IFNULL(sum(product_order_pay_fee),0) as product_order_pay_fee",
                "IFNULL(sum(product_order_refund_num),0) as product_order_refund_num",
                "IFNULL(sum(product_order_refund_fee),0) as product_order_refund_fee",
                "IFNULL(sum(recharge_order_num),0) as recharge_order_num",
                "IFNULL(sum(recharge_order_fee),0) as recharge_order_fee",
                "IFNULL(sum(balance_pay_fee),0) as balance_pay_fee",
                "IFNULL(sum(brokerage_fee),0) as brokerage_fee")
                .between("date", startDate, endDate);
        TradingDayRecord record = baseMapper.selectOne(wrapper);
        if (ObjectUtil.isEmpty(record)) {
            record = new TradingDayRecord();
            record.setProductOrderNum(0);
            record.setProductOrderPayNum(0);
            record.setProductOrderPayFee(BigDecimal.ZERO);
            record.setProductOrderRefundNum(0);
            record.setProductOrderRefundFee(BigDecimal.ZERO);
            record.setRechargeOrderNum(0);
            record.setRechargeOrderFee(BigDecimal.ZERO);
            record.setBalancePayFee(BigDecimal.ZERO);
            record.setBrokerageFee(BigDecimal.ZERO);
        }
        return record;
    }
}
