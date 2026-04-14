package co.yixiang.common.core.utils;

import co.yixiang.common.core.constant.SecurityConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Objects;

/**
 * 国际化工具类
 * 支持中文（zh-CN）、英文（en-US）、西班牙语（es-ES）
 * 
 * @author yshop
 */
public class I18nUtil {

    private static final Logger log = LoggerFactory.getLogger(I18nUtil.class);

    private static MessageSource messageSource;

    /**
     * 注入 MessageSource
     * 通过 Spring 容器自动注入
     */
    public I18nUtil(MessageSource messageSource) {
        I18nUtil.messageSource = messageSource;
    }

    /**
     * 静态设置 MessageSource（用于非 Spring 管理的环境）
     */
    public static void setMessageSource(MessageSource source) {
        I18nUtil.messageSource = source;
    }

    /**
     * 获取当前请求的 Locale
     * 优先从请求头 Accept-Language 获取，其次使用默认 Locale
     */
    public static Locale getCurrentLocale() {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String acceptLanguage = request.getHeader(SecurityConstants.ACCEPT_LANGUAGE);
            if (StringUtils.isNotBlank(acceptLanguage)) {
                return parseLocale(acceptLanguage);
            }
        }
        return LocaleContextHolder.getLocale();
    }

    /**
     * 解析 Locale 字符串
     * 支持格式：zh-CN, en-US, es-ES, zh_CN, en_US, es_ES, zh, en, es
     */
    public static Locale parseLocale(String localeStr) {
        if (StringUtils.isBlank(localeStr)) {
            return Locale.SIMPLIFIED_CHINESE;
        }
        
        // 替换 - 为 _
        localeStr = localeStr.replace('-', '_');
        
        String[] parts = localeStr.split("_");
        if (parts.length == 2) {
            return new Locale(parts[0].toLowerCase(), parts[1].toUpperCase());
        } else if (parts.length == 1) {
            switch (parts[0].toLowerCase()) {
                case "zh":
                    return Locale.SIMPLIFIED_CHINESE;
                case "en":
                    return Locale.US;
                case "es":
                    return new Locale("es", "ES");
                default:
                    return Locale.SIMPLIFIED_CHINESE;
            }
        }
        return Locale.SIMPLIFIED_CHINESE;
    }

    /**
     * 获取国际化消息（无参数）
     * 
     * @param code 消息代码
     * @return 国际化后的消息
     */
    public static String getMessage(String code) {
        return getMessage(code, null);
    }

    /**
     * 获取国际化消息（带参数）
     * 
     * @param code 消息代码
     * @param args 参数数组
     * @return 国际化后的消息
     */
    public static String getMessage(String code, Object... args) {
        if (messageSource == null) {
            log.warn("MessageSource not initialized, returning code: {}", code);
            return code;
        }
        
        Locale locale = getCurrentLocale();
        try {
            return messageSource.getMessage(code, args, locale);
        } catch (Exception e) {
            log.warn("Failed to get message for code: {}, locale: {}, error: {}", 
                    code, locale, e.getMessage());
            // 找不到消息时返回代码本身
            return code;
        }
    }

    /**
     * 获取国际化消息（指定 Locale）
     * 
     * @param code 消息代码
     * @param locale 语言环境
     * @param args 参数数组
     * @return 国际化后的消息
     */
    public static String getMessage(String code, Locale locale, Object... args) {
        if (messageSource == null) {
            log.warn("MessageSource not initialized, returning code: {}", code);
            return code;
        }
        
        try {
            return messageSource.getMessage(code, args, locale);
        } catch (Exception e) {
            log.warn("Failed to get message for code: {}, locale: {}, error: {}", 
                    code, locale, e.getMessage());
            return code;
        }
    }

    /**
     * 判断是否为中文环境
     */
    public static boolean isZhCN() {
        Locale locale = getCurrentLocale();
        return Locale.SIMPLIFIED_CHINESE.equals(locale) || 
               "zh".equals(locale.getLanguage());
    }

    /**
     * 判断是否为英文环境
     */
    public static boolean isEnUS() {
        Locale locale = getCurrentLocale();
        return Locale.US.equals(locale) || 
               ("en".equals(locale.getLanguage()) && "US".equals(locale.getCountry()));
    }

    /**
     * 判断是否为西班牙语环境
     */
    public static boolean isEsES() {
        Locale locale = getCurrentLocale();
        return "es".equals(locale.getLanguage()) && "ES".equals(locale.getCountry());
    }

    /**
     * 获取支持的 Locale 列表
     */
    public static Locale[] getSupportedLocales() {
        return new Locale[] {
            Locale.SIMPLIFIED_CHINESE,
            Locale.US,
            new Locale("es", "ES")
        };
    }

    /**
     * 根据租户默认语言获取 Locale
     * 
     * @param tenantDefaultLanguage 租户默认语言代码（如：zh-CN, en-US, es-ES）
     * @return Locale
     */
    public static Locale getLocaleByTenantLanguage(String tenantDefaultLanguage) {
        if (StringUtils.isBlank(tenantDefaultLanguage)) {
            return Locale.SIMPLIFIED_CHINESE;
        }
        return parseLocale(tenantDefaultLanguage);
    }
}
