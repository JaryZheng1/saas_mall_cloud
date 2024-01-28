/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.mall.service.impl;

import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.service.admin.mall.mapper.YxAppVersionMapper;
import co.yixiang.mall.biz.service.admin.mall.service.YxAppVersionService;
import co.yixiang.mall.common.shop.domain.YxAppVersion;
import co.yixiang.mall.common.shop.dto.YxAppVersionDto;
import co.yixiang.mall.common.shop.dto.YxAppVersionQueryCriteria;
import com.github.pagehelper.PageInfo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
* @author lioncity
* @date 2020-12-09
*/
@Service
@AllArgsConstructor
//@CacheConfig(cacheNames = "yxAppVersion")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class YxAppVersionServiceImpl extends BaseServiceImpl<YxAppVersionMapper, YxAppVersion> implements YxAppVersionService {

    private final IGenerator generator;

    @Override
    //@Cacheable
    public PageResult<YxAppVersionDto> queryAll(YxAppVersionQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<YxAppVersion> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page,YxAppVersionDto.class);
    }


    @Override
    //@Cacheable
    public List<YxAppVersion> queryAll(YxAppVersionQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(YxAppVersion.class, criteria));
    }


    @Override
    public void download(List<YxAppVersionDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (YxAppVersionDto yxAppVersion : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put(" isDel",  yxAppVersion.getIsDel());
            map.put("更新时间", yxAppVersion.getCreateTime());
            map.put(" updateTime",  yxAppVersion.getUpdateTime());
            map.put("版本code", yxAppVersion.getVersionCode());
            map.put("版本名称", yxAppVersion.getVersionName());
            map.put("版本描述", yxAppVersion.getVersionInfo());
            map.put("安卓下载链接", yxAppVersion.getAndroidUrl());
            map.put("是否强制升级", yxAppVersion.getForceUpdate());
            map.put("ios store应用商店链接", yxAppVersion.getIosUrl());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }
}
