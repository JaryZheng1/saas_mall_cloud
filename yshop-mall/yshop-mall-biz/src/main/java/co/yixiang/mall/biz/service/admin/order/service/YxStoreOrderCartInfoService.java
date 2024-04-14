/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.biz.service.admin.order.service;

import co.yixiang.common.mproot.common.service.BaseService;
import co.yixiang.mall.common.cart.vo.YxStoreCartQueryVo;
import co.yixiang.mall.common.order.domain.YxStoreOrderCartInfo;
import co.yixiang.mall.common.order.dto.YxStoreOrderCartInfoDto;
import co.yixiang.mall.common.order.dto.YxStoreOrderCartInfoQueryCriteria;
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
public interface YxStoreOrderCartInfoService  extends BaseService<YxStoreOrderCartInfo> {

    /**
     * 添加购物车商品信息
     * @param oid 订单id
     * @param orderId
     * @param cartInfo 购物车信息
     */
    void saveCartInfo(Long oid, String orderId, List<YxStoreCartQueryVo> cartInfo);

    YxStoreOrderCartInfo findByUni(String unique);


    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    Map<String,Object> queryAll(YxStoreOrderCartInfoQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<YxStoreOrderCartInfoDto>
    */
    List<YxStoreOrderCartInfo> queryAll(YxStoreOrderCartInfoQueryCriteria criteria);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<YxStoreOrderCartInfoDto> all, HttpServletResponse response) throws IOException;

    /**
     * 根据时间、商品id获取销售件数
     * @param date 时间，格式'yyyy-MM-dd'
     * @param productId 商品id
     */
    Integer getSalesNumByDateAndProductId(String date,Long productId);

    /**
     * 根据时间、商品id获取销售额
     *
     * @param date      时间，格式'yyyy-MM-dd'
     * @param productId 商品id
     */
    BigDecimal getSalesByDateAndProductId(String date, Long productId);

}
