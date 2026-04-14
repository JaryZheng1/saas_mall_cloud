package co.yixiang.common.tenant.config;

import co.yixiang.common.tenant.interceptor.TenantContextHandlerInterceptor;
import co.yixiang.common.tenant.interceptor.TenantLanguageInterceptor;
import lombok.AllArgsConstructor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 公共配置类，一些公共工具配置
 *
 * @author zuihou
 * @date 2018/8/25
 */
@AllArgsConstructor
public class GlobalMvcConfigurer implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 租户上下文拦截器
        registry.addInterceptor(new TenantContextHandlerInterceptor())
                .addPathPatterns("/**")
                .order(-20);

        // 租户语言拦截器（在租户上下文之后执行）
        registry.addInterceptor(new TenantLanguageInterceptor())
                .addPathPatterns("/**")
                .order(-19);
    }
}
