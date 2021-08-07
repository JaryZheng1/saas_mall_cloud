/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.upms.biz.tenant.mapper;

import co.yixiang.common.mproot.common.mapper.CoreMapper;
import co.yixiang.upms.common.system.domain.Menu;
import co.yixiang.upms.common.tenant.domain.YshopTenant;
import com.baomidou.mybatisplus.annotation.SqlParser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
* @author Bug
* @date 2021-07-03
*/
@Repository
public interface YshopTenantMapper extends CoreMapper<YshopTenant> {

    /**
     * 给租户设置菜单
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Insert("INSERT INTO `menu` ( `i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, `tenant_id`) \n" +
            " SELECT `i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, #{tenantId} FROM menu WHERE tenant_id='0000';")
    int inserTenantMenu(@Param("tenantId")String tenantId);


    /**
     * 给租户设置菜单
     * @param menu
     * @return
     */
    @SqlParser(filter = true)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    @Insert("INSERT INTO `menu` ( `i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `is_del`, `tenant_id`) \n" +
            " VALUES (#{iFrame}, #{name}, #{component}, #{pid},#{sort},#{icon},#{path},#{cache},#{hidden},#{componentName},now(),#{permission},#{type}, 0,#{tenantId});")
    Long insertTenantMenus(Menu menu);


    /**
     * 根据租户ID获取所有菜单ID
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Select("SELECT id from menu where  tenant_id=#{tenantId}")
    List<Long> getMenuIdListByTenantId(@Param("tenantId")String tenantId);

    /**
     * 为租户新增默认角色
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Insert("INSERT INTO `role` (`name`, `remark`, `data_scope`, `level`, `create_time`, `permission`, `is_del`, `tenant_id`) \n" +
            "VALUES ( '超级管理员', '超级管理员', '全部', 1, now(), 'admin', 0, #{tenantId});")
    int insertTenantRole(@Param("tenantId")String tenantId);


    /**
     * 根据租户ID获取角色ID
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Select("SELECT id from role where  tenant_id=#{tenantId} limit 1")
    Long getRoleIdByTenantId(@Param("tenantId")String tenantId);


    /**
     * 初始化部门信息
     * @param tenantId
     * @param tenantName
     * @return
     */
    @Insert("INSERT INTO `dept` ( `name`, `pid`, `enabled`, `create_time`, `update_time`, `is_del`, `tenant_id`) \n" +
            "    VALUES (#{tenantName}, 0, b'1', now(), NULL, 0, #{tenantId});")
    int insertTenantDept(@Param("tenantId")String tenantId,@Param("tenantName")String tenantName);

    /**
     * 根据租户ID 获取部门ID
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Select("SELECT id from dept where  tenant_id=#{tenantId} limit 1")
    Long getDeptIdByTenantId(@Param("tenantId")String tenantId);

    /**
     * 初始化岗位信息
     * @param tenantId
     * @param deptId
     * @return
     */
    @SqlParser(filter = true)
    @Insert("INSERT INTO `job` ( `name`, `enabled`, `sort`, `dept_id`, `create_time`, `update_time`, `is_del`, `tenant_id`)\n" +
            " VALUES ('初始化岗位', b'1', 1, #{deptId}, now(), NULL, 0,#{tenantId});")
    int insertTenantJob(@Param("tenantId")String tenantId,@Param("deptId")Long deptId);

    /**
     * 获取job
     * @param tenantId
     * @return
     */
    @SqlParser(filter = true)
    @Select("SELECT id from job where  tenant_id=#{tenantId} limit 1")
    Long getJobIdByTenantId(@Param("tenantId")String tenantId);

    @SqlParser(filter = true)
    @Insert("INSERT INTO `user` (`email`, `enabled`, `password`, `username`, `dept_id`, `phone`, `job_id`, `create_time`, `nick_name`, `sex`, `is_del`, `tenant_id`) \n" +
            "VALUES (#{email}, 1, #{pwd}, #{userName}, #{deptId}, '18888888888', #{jobId}, now(), #{userName}, '男',  0, #{tenantId});")
    int insertTenantUserInfo(@Param("email")String email,@Param("pwd")String pwd,@Param("userName")String userName,@Param("deptId")Long deptId,@Param("jobId")Long jobId,@Param("tenantId")String tenantId);
    @SqlParser(filter = true)

    @Select("SELECT id from user where  tenant_id=#{tenantId} limit 1")
    Long getUserIdByTenant(@Param("tenantId")String tenantId);
}
