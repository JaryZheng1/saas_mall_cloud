/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.customer.service;

import co.yixiang.common.mproot.common.service.BaseService;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.mall.common.customer.domain.YxStoreCustomer;
import co.yixiang.mall.common.customer.dto.YxStoreCustomerDto;
import co.yixiang.mall.common.customer.dto.YxStoreCustomerQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
* @author Bug
* @date 2020-12-10
*/
public interface YxStoreCustomerService  extends BaseService<YxStoreCustomer> {

    /**
    * 查询数据分页
    * @param criteria 条件
    * @param pageable 分页参数
    * @return Map<String,Object>
    */
    PageResult<YxStoreCustomerDto> queryAll(YxStoreCustomerQueryCriteria criteria, Pageable pageable);

    /**
    * 查询所有数据不分页
    * @param criteria 条件参数
    * @return List<YxStoreCustomerDto>
    */
    List<YxStoreCustomer> queryAll(YxStoreCustomerQueryCriteria criteria);

    /**
    * 导出数据
    * @param all 待导出的数据
    * @param response /
    * @throws IOException /
    */
    void download(List<YxStoreCustomerDto> all, HttpServletResponse response) throws IOException;
}
