/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.common.shop.dto;

import co.yixiang.common.mproot.annotation.Query;
import lombok.Data;

/**
* @author hupeng
* @date 2020-05-12
*/
@Data
public class YxSystemGroupDataQueryCriteria{

    // 精确
    @Query
    private String groupName;

    @Query
    private Integer status;
}
