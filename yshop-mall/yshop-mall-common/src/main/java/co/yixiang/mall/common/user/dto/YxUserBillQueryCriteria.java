/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.common.user.dto;

import co.yixiang.common.mproot.annotation.Query;
import lombok.Data;

/**
* @author hupeng
* @date 2020-05-12
*/
@Data
public class YxUserBillQueryCriteria{
    private String nickname;
    private String category;
    private String type;
    @Query(type = Query.Type.EQUAL)
    private Integer pm;
    @Query(type = Query.Type.EQUAL)
    private String title;
    private String startTime;

    private String endTime;
}
