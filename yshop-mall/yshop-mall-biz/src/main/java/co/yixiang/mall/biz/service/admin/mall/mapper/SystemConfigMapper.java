/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.service.admin.mall.mapper;

import co.yixiang.common.mproot.common.mapper.CoreMapper;
import co.yixiang.mall.common.shop.domain.YxSystemConfig;
import com.baomidou.mybatisplus.annotation.SqlParser;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
* @author hupeng
* @date 2020-05-12
*/
@Repository
public interface SystemConfigMapper extends CoreMapper<YxSystemConfig> {


    /**
     * 获取所有的配置信息
     *
     * @return {@link List}<{@link YxSystemConfig}>
     */
    @SqlParser(filter = true)
    @Select("SELECT id, menu_name, value, sort, status, tenant_id FROM yx_system_config")
    List<YxSystemConfig> selectSystemConfigList();

}
