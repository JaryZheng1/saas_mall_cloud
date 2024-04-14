package co.yixiang.mall.biz.service.admin.sales.service.impl;

import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.mall.biz.service.admin.sales.service.StoreAfterSalesStatusService;
import co.yixiang.mall.biz.service.admin.sales.mapper.StoreAfterSalesStatusMapper;
import co.yixiang.mall.common.sales.domain.StoreAfterSalesStatus;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author : gzlv 2021/6/27 15:56
 */
@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class StoreAfterSalesStatusServiceImpl extends BaseServiceImpl<StoreAfterSalesStatusMapper, StoreAfterSalesStatus> implements StoreAfterSalesStatusService {
}
