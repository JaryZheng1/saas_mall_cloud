/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.common.dashboard.dto;

import lombok.Data;
import java.io.Serializable;

/**
* @author yshop
* @date 2022-12-11
*/
@Data
public class ShoppingProductDayRecordDto implements Serializable {

    private Long id;

    /** 日期 */
    private String date;

    /** 新增商品数量 */
    private Integer addProductNum;

    /** 浏览量 */
    private Integer pageView;

    /** 收藏量 */
    private Integer collectNum;

    /** 加购件数 */
    private Integer addCartNum;

    /** 下单商品数 */
    private Integer orderProductNum;

    /** 交易成功商品数 */
    private Integer orderSuccessProductNum;

    /** 租户ID */
    private String tenantId;
}
