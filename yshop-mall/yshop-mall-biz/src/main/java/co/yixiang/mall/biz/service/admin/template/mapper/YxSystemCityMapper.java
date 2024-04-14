/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.service.admin.template.mapper;

import co.yixiang.common.mproot.common.mapper.CoreMapper;
import co.yixiang.mall.common.shop.domain.YxSystemConfig;
import co.yixiang.mall.common.template.domain.YxSystemCity;
import com.baomidou.mybatisplus.annotation.SqlParser;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
* @author hupeng
* @date 2020-06-29
*/
@Repository
public interface YxSystemCityMapper extends CoreMapper<YxSystemCity> {


    /**
     * 获取所有城市信息
     *
     * @return {@link List}<{@link YxSystemCity}>
     */
    @SqlParser(filter = true)
    @Select("SELECT id, city_id, `level`, parent_id, area_code, name, merger_name, lng, lat, is_show, tenant_id FROM yx_system_city")
    List<YxSystemCity> selectSystemCityList();

}
