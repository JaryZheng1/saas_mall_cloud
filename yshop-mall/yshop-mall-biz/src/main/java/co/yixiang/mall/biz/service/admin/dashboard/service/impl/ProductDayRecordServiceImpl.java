/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.dashboard.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import co.yixiang.common.core.constant.Constants;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.dashboard.mapper.ProductDayRecordMapper;
import co.yixiang.mall.biz.service.admin.dashboard.service.ProductDayRecordService;
import co.yixiang.mall.common.dashboard.domain.ProductDayRecord;
import co.yixiang.mall.common.dashboard.dto.ProductDayRecordDto;
import co.yixiang.mall.common.dashboard.dto.ProductDayRecordQueryCriteria;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.pagehelper.PageHelper;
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
//@CacheConfig(cacheNames = "productDayRecord")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class ProductDayRecordServiceImpl extends BaseServiceImpl<ProductDayRecordMapper, ProductDayRecord> implements ProductDayRecordService {

    private final IGenerator generator;

    @Override
    //@Cacheable
    public PageResult<ProductDayRecordDto> queryAll(ProductDayRecordQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<ProductDayRecord> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page,ProductDayRecordDto.class);
    }


    @Override
    //@Cacheable
    public List<ProductDayRecord> queryAll(ProductDayRecordQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(ProductDayRecord.class, criteria));
    }


    @Override
    public void download(List<ProductDayRecordDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ProductDayRecordDto productDayRecord : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("日期", productDayRecord.getDate());
            map.put("商品id", productDayRecord.getProductId());
            map.put("浏览量", productDayRecord.getPageView());
            map.put("收藏量", productDayRecord.getCollectNum());
            map.put("加购件数", productDayRecord.getAddCartNum());
            map.put("下单商品数（销售件数）", productDayRecord.getOrderProductNum());
            map.put("销售额", productDayRecord.getOrderSuccessProductFee());
            map.put("租户ID", productDayRecord.getTenantId());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Override
    public PageResult<ProductDayRecordDto> getRanking(ProductDayRecordQueryCriteria criteria, Pageable pageable) {
        String startDate;
        String endDate;
        DateTime date = DateUtil.date();
        switch (criteria.getDateLimit()){
            case Constants.SEARCH_DATE_YESTERDAY:
                startDate = DateUtil.yesterday().toString("yyyy-MM-dd");
                endDate = DateUtil.yesterday().toString("yyyy-MM-dd");
                break;
            case Constants.SEARCH_DATE_LATELY_7:
                startDate = DateUtil.offsetDay(date, -7).toString("yyyy-MM-dd");
                endDate = DateUtil.yesterday().toString("yyyy-MM-dd");
                break;
            case Constants.SEARCH_DATE_LATELY_30:
                startDate = DateUtil.offsetDay(date, -30).toString("yyyy-MM-dd");
                endDate = DateUtil.yesterday().toString("yyyy-MM-dd");
                break;
            case Constants.SEARCH_DATE_WEEK:
                startDate = DateUtil.beginOfWeek(date).toString("yyyy-MM-dd");
                endDate = DateUtil.endOfWeek(date).toString("yyyy-MM-dd");
            case Constants.SEARCH_DATE_MONTH:
                startDate = DateUtil.beginOfMonth(date).toString("yyyy-MM-dd");
                endDate = DateUtil.endOfMonth(date).toString("yyyy-MM-dd");
                break;
            case Constants.SEARCH_DATE_YEAR:
                startDate = DateUtil.beginOfYear(date).toString("yyyy-MM-dd");
                endDate = DateUtil.endOfYear(date).toString("yyyy-MM-dd");
                break;
            default:
                String[] split = criteria.getDateLimit().split(",");
                if (split.length < 2) {
                    throw new BadRequestException("请选择正确的时间范围");
                }
                startDate = DateUtil.parse(split[0]).toString("yyyy-MM-dd");
                endDate = DateUtil.parse(split[1]).toString("yyyy-MM-dd");
                break;
        }
        PageHelper.startPage(pageable.getPageNumber(), pageable.getPageSize());

        QueryWrapper<ProductDayRecord> wrapper = new QueryWrapper<>();
        wrapper.select("product_id", "sum(page_view) as page_view", "sum(collect_num) as collect_num",
                "sum(add_cart_num) as add_cart_num",
                "sum(order_product_num) as order_product_num",
                "sum(order_success_product_fee) as order_success_product_fee")
                .between("date", startDate, endDate)
                .groupBy("product_id");
        switch (criteria.getSortKey()) {
            case "pageViews":
                wrapper.orderByDesc("page_view");
                break;
            case "collectNum":
                wrapper.orderByDesc("collect_num");
                break;
            case "addCartNum":
                wrapper.orderByDesc("add_cart_num");
                break;
            case "salesNum":
                wrapper.orderByDesc("order_product_num");
                break;
            case "salesAmount":
                wrapper.orderByDesc("order_success_product_fee");
                break;
        }
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ProductDayRecord> pageModel = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageable.getPageNumber(),
                pageable.getPageSize());
        IPage<ProductDayRecord> pageList = baseMapper.selectPage(pageModel, wrapper);

        PageInfo<ProductDayRecord> page = new PageInfo<>(pageList.getRecords());
        return generator.convertPageInfo(page,ProductDayRecordDto.class);
    }
}
