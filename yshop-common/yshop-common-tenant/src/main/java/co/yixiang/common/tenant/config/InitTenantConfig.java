package co.yixiang.common.tenant.config;

import co.yixiang.common.tenant.TenantConfig;
import co.yixiang.common.tenant.YshopTenantHandler;
import co.yixiang.common.tenant.mapper.InitTenantMapper;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * init租户配置
 *
 * @author lioncity
 * @date 2021/06/09
 */
@Configuration
@EnableConfigurationProperties(TenantConfig.class)
@ConditionalOnProperty(name = "yshop.tenant.enabled", matchIfMissing = true)
public class InitTenantConfig {

    @Resource
    private TenantConfig tenantConfig;


    @PostConstruct
    public void init() {
        System.out.println("init...");
    }

    @Bean
    @ConditionalOnClass
    public GlobalMvcConfigurer getGlobalMvcConfigurer() {
        return new GlobalMvcConfigurer();
    }

    @Bean
    @ConditionalOnClass
    public TenantRunner tenantRunner(InitTenantMapper initTenantMapper, TenantConfig tenantConfig) {
        return new TenantRunner(initTenantMapper, tenantConfig);
    }


    @Bean
    @ConditionalOnMissingBean
    public TenantConfig tenantConfig() {
        return new TenantConfig();
    }

    /**
     * 新多租户插件配置,一缓和二缓遵循mybatis的规则,需要设置 MybatisConfiguration#useDeprecatedExecutor = false 避免缓存万一出现问题
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new YshopTenantHandler(tenantConfig)));
        // 如果用了分页插件注意先 add TenantLineInnerInterceptor 再 add PaginationInnerInterceptor
        // 用了分页插件必须设置 MybatisConfiguration#useDeprecatedExecutor = false
//        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }

}
