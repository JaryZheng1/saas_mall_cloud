/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.service.admin.order.mapper;


import co.yixiang.common.mproot.common.mapper.CoreMapper;
import co.yixiang.mall.common.order.domain.YxStoreOrderCartInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
* @author hupeng
* @date 2020-05-12
*/
@Repository
public interface StoreOrderCartInfoMapper extends CoreMapper<YxStoreOrderCartInfo> {


    @Select(" SELECT IFNULL(SUM(JSON_EXTRACT(cart_info, '$.cartNum')), 0) as pay_num from yx_store_order_cart_info\n" +
            " WHERE order_id in (SELECT id FROM `yx_store_order` where paid = 1 and date_format(create_time, '%Y-%m-%d') = #{date})\n" +
            " AND product_id = #{productId}\n")
    Integer getSalesNumByDateAndProductId(@Param("date") String date, @Param("productId") Long productId);

    @Select(" SELECT IFNULL(SUM(JSON_EXTRACT(cart_info, '$.truePrice')), 0) as price from yx_store_order_cart_info\n" +
            " WHERE order_id in (SELECT id FROM `yx_store_order` where paid = 1 and date_format(create_time, '%Y-%m-%d') = #{date})\n" +
            " AND product_id = #{productId}\n")
    BigDecimal getSalesByDateAndProductId(@Param("date") String date, @Param("productId") Long productId);
}
