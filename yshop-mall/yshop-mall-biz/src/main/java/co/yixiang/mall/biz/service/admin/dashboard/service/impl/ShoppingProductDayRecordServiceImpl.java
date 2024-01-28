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
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.dashboard.mapper.ShoppingProductDayRecordMapper;
import co.yixiang.mall.biz.service.admin.dashboard.service.ShoppingProductDayRecordService;
import co.yixiang.mall.common.dashboard.domain.ShoppingProductDayRecord;
import co.yixiang.mall.common.dashboard.dto.ShoppingProductDayRecordDto;
import co.yixiang.mall.common.dashboard.dto.ShoppingProductDayRecordQueryCriteria;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
//@CacheConfig(cacheNames = "shoppingProductDayRecord")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class ShoppingProductDayRecordServiceImpl extends BaseServiceImpl<ShoppingProductDayRecordMapper, ShoppingProductDayRecord> implements ShoppingProductDayRecordService {

    private final IGenerator generator;

    @Override
    //@Cacheable
    public PageResult<ShoppingProductDayRecordDto> queryAll(ShoppingProductDayRecordQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<ShoppingProductDayRecord> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page,ShoppingProductDayRecordDto.class);
    }


    @Override
    //@Cacheable
    public List<ShoppingProductDayRecord> queryAll(ShoppingProductDayRecordQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(ShoppingProductDayRecord.class, criteria));
    }


    @Override
    public void download(List<ShoppingProductDayRecordDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ShoppingProductDayRecordDto shoppingProductDayRecord : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("日期", shoppingProductDayRecord.getDate());
            map.put("新增商品数量", shoppingProductDayRecord.getAddProductNum());
            map.put("浏览量", shoppingProductDayRecord.getPageView());
            map.put("收藏量", shoppingProductDayRecord.getCollectNum());
            map.put("加购件数", shoppingProductDayRecord.getAddCartNum());
            map.put("下单商品数", shoppingProductDayRecord.getOrderProductNum());
            map.put("交易成功商品数", shoppingProductDayRecord.getOrderSuccessProductNum());
            map.put("租户ID", shoppingProductDayRecord.getTenantId());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Override
    public List<ShoppingProductDayRecord> findTrendDataOfBetween(String startDate, String endDate) {
        QueryWrapper<ShoppingProductDayRecord> wrapper = new QueryWrapper<>();
        wrapper.select("id", "date", "page_view", "collect_num", "order_product_num", "order_success_product_num")
                .between("date", startDate, endDate)
                .orderByAsc("id");
        return baseMapper.selectList(wrapper);
    }

    @Override
    public ShoppingProductDayRecord getByDate(String date) {
        ShoppingProductDayRecord shoppingProductDayRecord = this.lambdaQuery()
                .eq(ShoppingProductDayRecord::getDate, date)
                .one();
        if (ObjectUtil.isEmpty(shoppingProductDayRecord)) {
            shoppingProductDayRecord = new ShoppingProductDayRecord();
            shoppingProductDayRecord.setDate(date);
            shoppingProductDayRecord.setAddProductNum(0);
            shoppingProductDayRecord.setPageView(0);
            shoppingProductDayRecord.setCollectNum(0);
            shoppingProductDayRecord.setAddCartNum(0);
            shoppingProductDayRecord.setOrderProductNum(0);
            shoppingProductDayRecord.setOrderSuccessProductNum(0);
        }
        return shoppingProductDayRecord;
    }

    @Override
    public ShoppingProductDayRecord getByTimeInterval(String startDate, String endDate) {
        QueryWrapper<ShoppingProductDayRecord> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(sum(add_product_num),0) as add_product_num",
                "IFNULL(sum(page_view),0) as page_view",
                "IFNULL(sum(collect_num),0) as collect_num",
                "IFNULL(sum(add_cart_num),0) as add_cart_num",
                "IFNULL(sum(order_product_num),0) as order_product_num",
                "IFNULL(sum(order_success_product_num),0) as order_success_product_num")
                .ge("date", startDate)
                .le("date", endDate);
        return baseMapper.selectOne(wrapper);
    }
}
