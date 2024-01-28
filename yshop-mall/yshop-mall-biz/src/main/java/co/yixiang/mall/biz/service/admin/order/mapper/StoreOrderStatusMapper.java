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
import co.yixiang.mall.common.order.domain.YxStoreOrderStatus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
* @author hupeng
* @date 2020-05-12
*/
@Repository
public interface StoreOrderStatusMapper extends CoreMapper<YxStoreOrderStatus> {


    @Select(" SELECT IFNULL(sum(o.refund_price),0) FROM `yx_store_order_status` os\n" +
            " LEFT JOIN yx_store_order o on os.oid = o.id\n" +
            " WHERE date_format(os.change_time, '%Y-%m-%d') = #{date}\n" +
            " AND os.change_type = 'refund_price'")
    BigDecimal getRefundOrderAmountByDate( @Param("date") String date);
}
