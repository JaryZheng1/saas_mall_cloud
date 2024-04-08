/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.common.tenant.config;

import co.yixiang.common.tenant.TenantConfig;
import co.yixiang.common.tenant.YshopTenantHandler;
import co.yixiang.common.tenant.mapper.InitTenantMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * @author hupeng
 * @date 2019-01-07
 */
@Component
@Order(1)
public class TenantRunner implements ApplicationRunner {

    private final InitTenantMapper initTenantMapper;
    private final TenantConfig tenantConfig;
    public TenantRunner(InitTenantMapper initTenantMapper, TenantConfig tenantConfig) {
        this.initTenantMapper = initTenantMapper;
        this.tenantConfig=tenantConfig;
    }

    /**
     * 项目启动时重新激活启用的定时任务
     * @param applicationArguments /
     */
    @Override
    public void run(ApplicationArguments applicationArguments){
        System.out.println("--------------------注入多租户表---------------------");
        YshopTenantHandler.TENANT_TABLES.addAll(initTenantMapper.getTenantTable(tenantConfig.getTenantIdColumn()));
        System.out.println("--------------------多租户表注入完成---------------------");
    }
}
