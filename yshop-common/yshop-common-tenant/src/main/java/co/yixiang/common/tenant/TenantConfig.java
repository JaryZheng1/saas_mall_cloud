package co.yixiang.common.tenant;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 租户配置
 *
 * @Classname TenantConfig
 * @Description 多租户配置
 * @Author Created by bug
 * @date 2021/06/09
 */
@Data
@ConfigurationProperties(prefix = "yshop.tenant")
public class TenantConfig {

    /**
     * 租户id列名
     */
    private String tenantIdColumn;

    /**
     * 是否启用多租户模式
     */
    private boolean enabled;
}
