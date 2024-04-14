/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.service.admin.user.service;

import co.yixiang.common.mproot.common.service.BaseService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.domain.YxUserRecharge;
import co.yixiang.mall.common.mall.dto.YxUserRechargeDto;
import co.yixiang.mall.common.mall.dto.YxUserRechargeQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
* @author hupeng
* @date 2020-05-12
*/
public interface YxUserRechargeService  extends BaseService<YxUserRecharge> {


    void updateRecharge(YxUserRecharge userRecharge);

    YxUserRecharge getInfoByOrderId(String orderId);

    /**
     * 添加充值记录
     * @param user 用户
     * @param price 充值金额
     * @param paidPrice 赠送金额
     */
    String addRecharge(YxUser user, String price, String paidPrice);

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(YxUserRechargeQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<YxUserRechargeDto>
    */
    List<YxUserRecharge> queryAll(YxUserRechargeQueryCriteria criteria);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<YxUserRechargeDto> all, HttpServletResponse response) throws IOException;


    /**
     * 根据日期获取充值订单数量
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    Integer getRechargeOrderNumByDate(String date);

    /**
     * 根据日期获取充值订单金额
     * @param date 日期，yyyy-MM-dd格式
     * @return BigDecimal
     */
    BigDecimal getRechargeOrderAmountByDate(String date);

    /**
     * 根据时间获取充值用户数量
     * @param date 日期
     * @return Integer
     */
    Integer getRechargeUserNumByDate(String date);

    /**
     * 获取充值并支付总人数
     * @return Integer
     */
    Integer getTotalPeople();

    /**
     * 获取充值并支付总金额
     * @return BigDecimal
     */
    BigDecimal getTotalPrice();
}
