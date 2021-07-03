/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.upms.biz.tenant.service.impl;

import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.upms.common.tenant.domain.YshopTenant;
import co.yixiang.upms.common.tenant.dto.YshopTenantDto;
import co.yixiang.upms.common.tenant.dto.YshopTenantQueryCriteria;
import lombok.AllArgsConstructor;
import com.github.pagehelper.PageInfo;
import co.yixiang.upms.biz.tenant.service.YshopTenantService;
import co.yixiang.upms.biz.tenant.mapper.YshopTenantMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
// 默认不使用缓存
//import org.springframework.cache.annotation.CacheConfig;
//import org.springframework.cache.annotation.CacheEvict;
//import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
/**
* @author Bug
* @date 2021-07-03
*/
@Service
@AllArgsConstructor
//@CacheConfig(cacheNames = "yshopTenant")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class YshopTenantServiceImpl extends BaseServiceImpl<YshopTenantMapper, YshopTenant> implements YshopTenantService {

    private final IGenerator generator;

    @Override
    //@Cacheable
    public PageResult<YshopTenantDto> queryAll(YshopTenantQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<YshopTenant> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page,YshopTenantDto.class);
    }


    @Override
    //@Cacheable
    public List<YshopTenant> queryAll(YshopTenantQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(YshopTenant.class, criteria));
    }


    @Override
    public void download(List<YshopTenantDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (YshopTenantDto yshopTenant : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("租户名称", yshopTenant.getTenantName());
            map.put("租户代码", yshopTenant.getTenantCode());
            map.put("描述", yshopTenant.getRemark());
            map.put("创建日期", yshopTenant.getCreateTime());
            map.put(" updateTime",  yshopTenant.getUpdateTime());
            map.put(" isDel",  yshopTenant.getIsDel());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}
