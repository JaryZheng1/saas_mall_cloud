/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.dashboard.service;

import co.yixiang.common.mproot.common.service.BaseService;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.mall.common.dashboard.domain.ShoppingProductDayRecord;
import co.yixiang.mall.common.dashboard.dto.ShoppingProductDayRecordDto;
import co.yixiang.mall.common.dashboard.dto.ShoppingProductDayRecordQueryCriteria;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
/**
* @author yshop
* @date 2022-12-11
*/
public interface ShoppingProductDayRecordService  extends BaseService<ShoppingProductDayRecord> {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    PageResult<ShoppingProductDayRecordDto> queryAll(ShoppingProductDayRecordQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<ShoppingProductDayRecordDto>
    */
    List<ShoppingProductDayRecord> queryAll(ShoppingProductDayRecordQueryCriteria criteria);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<ShoppingProductDayRecordDto> all, HttpServletResponse response) throws IOException;

    /**
     * 根据时间范围返回趋势数据
     * @param startDate 开始日期,格式yyyy-MM-dd
     * @param endDate 结束日期,格式yyyy-MM-dd
     * @return List<ShoppingProductDayRecord>
     */
    List<ShoppingProductDayRecord> findTrendDataOfBetween(String startDate, String endDate);

    /**
     * 根据日期获取
     * @param date 日期
     * @return ShoppingProductDayRecord
     */
    ShoppingProductDayRecord getByDate(String date);

    /**
     * 获取时间区间的数据
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return ShoppingProductDayRecord
     */
    ShoppingProductDayRecord getByTimeInterval(String startDate, String endDate);
}
