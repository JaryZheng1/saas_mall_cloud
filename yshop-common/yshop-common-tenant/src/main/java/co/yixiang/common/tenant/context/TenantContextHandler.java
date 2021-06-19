package co.yixiang.common.tenant.context;


/**
 * 租户上下文处理程序
 *
 * @author lioncity
 * @date 2021/06/09
 */
public class TenantContextHandler {

    private static final ThreadLocal<String> THREAD_LOCAL = new ThreadLocal<>();

    public static void setTenant(String tenantId) {
        THREAD_LOCAL.set(tenantId);
    }

    public static String getTenantId() {
        return THREAD_LOCAL.get();
    }

    public static void clear() {
        THREAD_LOCAL.remove();
    }

}
