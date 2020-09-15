/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.common.category.dto;

import co.yixiang.common.mproot.annotation.Query;
import lombok.Data;

/**
* @author hupeng
* @date 2020-05-12
*/
@Data
public class YxStoreCategoryQueryCriteria{
    @Query
    private String cateName;
}
