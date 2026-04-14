package co.yixiang.common.tenant.interceptor;

import co.yixiang.common.core.constant.SecurityConstants;
import co.yixiang.common.tenant.context.TenantContextHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 租户语言拦截器
 * 从请求头获取语言设置，并设置到租户上下文中
 * 
 * @author yshop
 */
public class TenantLanguageInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TenantLanguageInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从请求头获取 Accept-Language
        String acceptLanguage = request.getHeader(SecurityConstants.ACCEPT_LANGUAGE);
        
        if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
            // 设置到租户上下文
            TenantContextHandler.setTenantLanguage(acceptLanguage);
            log.debug("Set tenant language from header: {}", acceptLanguage);
        } else {
            // 如果没有请求头，尝试使用租户默认语言
            String tenantLanguage = TenantContextHandler.getTenantLanguage();
            if (tenantLanguage == null) {
                tenantLanguage = SecurityConstants.TENANT_DEFAULT_LANGUAGE;
                TenantContextHandler.setTenantLanguage(tenantLanguage);
            }
            log.debug("Using default tenant language: {}", tenantLanguage);
        }
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理线程变量，防止内存泄漏
        TenantContextHandler.clearTenantLanguage();
    }
}
