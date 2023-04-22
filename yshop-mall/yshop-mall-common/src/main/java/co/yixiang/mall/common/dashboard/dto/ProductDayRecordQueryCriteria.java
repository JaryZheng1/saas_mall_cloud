/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.common.dashboard.dto;

import co.yixiang.common.mproot.annotation.Query;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
* @author yshop
* @date 2022-12-11
*/
@Data
public class ProductDayRecordQueryCriteria{

    @ApiModelProperty(value = "时间参数")
    @NotBlank(message = "请先选择时间")
    @Query(type = Query.Type.EQUAL)
    private String dateLimit;


    @ApiModelProperty(value = "排序参数:pageViews-浏览量,collectNum-收藏数,addCartNum-加购数,salesNum-销量,salesAmount-销售额")
    @NotBlank(message = "请选择排序参数")
    private String sortKey;
}
