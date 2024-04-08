/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.common.dashboard.domain;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
* @author yshop
* @date 2022-12-11
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("yx_product_day_record")
public class ProductDayRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 日期 */
    private String date;

    /** 商品id */
    private Long productId;

    /** 浏览量 */
    private Integer pageView;

    /** 收藏量 */
    private Integer collectNum;

    /** 加购件数 */
    private Integer addCartNum;

    /** 下单商品数（销售件数） */
    private Integer orderProductNum;

    /** 销售额 */
    private BigDecimal orderSuccessProductFee;

    /** 租户ID */
    private String tenantId;


    public void copy(ProductDayRecord source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}
