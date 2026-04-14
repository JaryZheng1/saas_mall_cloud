package co.yixiang.common.tenant.context;


/**
 * 租户上下文处理器（扩展支持语言设置）
 *
 * @author lioncity
 * @date 2021/06/09
 */
public class TenantContextHandler {

    private static final ThreadLocal<String> THREAD_LOCAL = new ThreadLocal<>();
    
    /**
     * 租户默认语言 ThreadLocal
     */
    private static final ThreadLocal<String> LANGUAGE_THREAD_LOCAL = new ThreadLocal<>();

    public static void setTenant(String tenantId) {
        THREAD_LOCAL.set(tenantId);
    }

    public static String getTenantId() {
        return THREAD_LOCAL.get();
    }

    public static void clear() {
        THREAD_LOCAL.remove();
        LANGUAGE_THREAD_LOCAL.remove();
    }
    
    /**
     * 设置租户默认语言
     * 
     * @param language 语言代码（如：zh-CN, en-US, es-ES）
     */
    public static void setTenantLanguage(String language) {
        LANGUAGE_THREAD_LOCAL.set(language);
    }
    
    /**
     * 获取租户默认语言
     * 
     * @return 语言代码，如果未设置则返回 null
     */
    public static String getTenantLanguage() {
        return LANGUAGE_THREAD_LOCAL.get();
    }
    
    /**
     * 清除租户语言设置
     */
    public static void clearTenantLanguage() {
        LANGUAGE_THREAD_LOCAL.remove();
    }
}
