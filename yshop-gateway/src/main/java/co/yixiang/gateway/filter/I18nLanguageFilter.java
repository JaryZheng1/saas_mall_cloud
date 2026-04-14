package co.yixiang.gateway.filter;

import co.yixiang.common.core.constant.SecurityConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 国际化语言透传过滤器
 * 在网关层解析 Accept-Language 请求头，并透传给下游微服务
 * 同时支持从租户配置中获取默认语言
 * 
 * @author yshop
 */
@Component
public class I18nLanguageFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(I18nLanguageFilter.class);

    /**
     * 支持的語言列表
     */
    private static final String[] SUPPORTED_LANGUAGES = {"zh-CN", "en-US", "es-ES"};

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 获取请求头中的 Accept-Language
        String acceptLanguage = exchange.getRequest().getHeaders().getFirst(SecurityConstants.ACCEPT_LANGUAGE);
        
        // 如果请求头中没有语言设置，使用默认语言
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            acceptLanguage = SecurityConstants.TENANT_DEFAULT_LANGUAGE;
            log.debug("No Accept-Language header found, using default: {}", acceptLanguage);
        } else {
            // 验证语言是否在支持列表中
            acceptLanguage = validateAndNormalizeLanguage(acceptLanguage);
            log.debug("Accept-Language header found: {}", acceptLanguage);
        }

        // 将语言信息添加到请求头，透传给下游服务
        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(builder -> builder.header(SecurityConstants.ACCEPT_LANGUAGE, acceptLanguage))
                .build();

        // 同时在响应头中返回当前使用的语言，方便前端确认
        modifiedExchange.getResponse().getHeaders()
                .add("X-Used-Language", acceptLanguage);

        return chain.filter(modifiedExchange);
    }

    /**
     * 验证并规范化语言代码
     * 支持格式：zh-CN, en-US, es-ES, zh_CN, en_US, es_ES, zh, en, es
     */
    private String validateAndNormalizeLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return SecurityConstants.TENANT_DEFAULT_LANGUAGE;
        }

        // 规范化格式：将下划线替换为连字符，转小写
        String normalized = language.trim().replace('_', '-').toLowerCase();
        
        // 处理特殊情况
        switch (normalized) {
            case "zh":
            case "zh-cn":
            case "zh-hans":
                return "zh-CN";
            case "en":
            case "en-us":
                return "en-US";
            case "es":
            case "es-es":
                return "es-ES";
            default:
                // 检查是否包含支持的语言前缀
                for (String supported : SUPPORTED_LANGUAGES) {
                    if (normalized.startsWith(supported.toLowerCase().substring(0, 2))) {
                        return supported;
                    }
                }
                // 不支持的语言，返回默认语言
                log.warn("Unsupported language: {}, using default: {}", language, SecurityConstants.TENANT_DEFAULT_LANGUAGE);
                return SecurityConstants.TENANT_DEFAULT_LANGUAGE;
        }
    }

    @Override
    public int getOrder() {
        // 设置较高的优先级，在其他过滤器之前执行
        return -1000;
    }
}
