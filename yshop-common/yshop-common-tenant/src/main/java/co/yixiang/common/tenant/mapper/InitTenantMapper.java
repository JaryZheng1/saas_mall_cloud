package co.yixiang.common.tenant.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface InitTenantMapper {
    /**
     * 查询所有包含租户字段的表
     * @param tenant_id
     * @return
     */
    @Select("SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS WHERE COLUMN_NAME = #{tenant_id}  AND TABLE_NAME NOT LIKE 'vw%';")
    List<String> getTenantTable(@Param("tenant_id")String tenant_id);
}
