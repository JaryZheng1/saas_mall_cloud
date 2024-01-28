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
import co.yixiang.common.mproot.common.service.BaseService;
import co.yixiang.mall.common.dashboard.domain.TradingDayRecord;
import co.yixiang.mall.common.dashboard.dto.TradingDayRecordDto;
import co.yixiang.mall.common.dashboard.dto.TradingDayRecordQueryCriteria;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
/**
* @author yshop
* @date 2022-12-11
*/
public interface TradingDayRecordService  extends BaseService<TradingDayRecord> {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    PageResult<TradingDayRecordDto>  queryAll(TradingDayRecordQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<TradingDayRecordDto>
    */
    List<TradingDayRecord> queryAll(TradingDayRecordQueryCriteria criteria);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<TradingDayRecordDto> all, HttpServletResponse response) throws IOException;


    /**
     * 根据日期获取记录
     * @param date 日期，yyyy-MM-dd
     * @return TradingDayRecord
     */
    TradingDayRecord getByDate(String date);

    /**
     * 获取时间段内的数据
     * @param startDate 日期，yyyy-MM-dd
     * @param endDate 日期，yyyy-MM-dd
     * @return TradingDayRecord
     */
    TradingDayRecord getByTimeInterval(String startDate, String endDate);
}
