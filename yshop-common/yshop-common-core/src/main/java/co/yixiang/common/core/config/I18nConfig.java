package co.yixiang.common.core.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

/**
 * 国际化配置类
 * 支持中文（zh-CN）、英文（en-US）、西班牙语（es-ES）
 * 
 * @author yshop
 */
@Configuration
public class I18nConfig {

    /**
     * 配置 MessageSource Bean
     * 加载 classpath:i18n/messages 下的国际化资源文件
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        // 设置国际化资源文件路径，多个用逗号分隔
        messageSource.setBasenames("classpath:i18n/messages", "classpath:i18n/common", "classpath:i18n/exception");
        // 设置默认编码为 UTF-8
        messageSource.setDefaultEncoding("UTF-8");
        // 设置缓存过期时间，单位毫秒，-1 表示永不过期，生产环境建议设置一个合理值
        messageSource.setCacheMillis(3600000);
        // 如果找不到对应的消息，是否使用消息代码本身作为默认消息
        messageSource.setUseCodeAsDefaultMessage(false);
        return messageSource;
    }

    /**
     * 配置 LocaleResolver
     * 根据请求头 Accept-Language 解析语言环境
     */
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        // 设置默认的 Locale 为中文
        localeResolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        return localeResolver;
    }
}
