package co.yixiang.common.tenant.interceptor;

import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.tenant.context.TenantContextHandler;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;


/**
 * 租户上下文处理程序拦截器
 *
 * @author lioncity
 * @date 2021/06/09
 */
@Slf4j
@NoArgsConstructor
public class TenantContextHandlerInterceptor implements HandlerInterceptor {
    //获取用户信息
    private final static String USER_INFO_URL = "/user/info";
    private final static String DOC_URL = "/v2/api-docs";
    private final static String PAY_NOTIFY_URL = "/wechat/notify";
    private final static String REFUND_NOTIFY_URL = "/notify/refund";
    private final static String FILE_URL = "/file/";
    private final static String ERROR_URL = "/error";
    private final static String WXMP_URL = "/wxmp/";
    private final static List<String> WHITELIST_URL= Arrays.asList("/logs/save");
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUrl=request.getRequestURI();
        log.info("requestUrl:{}",requestUrl);
        // 获取用户信息请求，不处理
        if (requestUrl.contains(USER_INFO_URL)||
                requestUrl.contains(PAY_NOTIFY_URL) ||
                requestUrl.contains(REFUND_NOTIFY_URL) ||
                WHITELIST_URL.contains(requestUrl)||
                DOC_URL.contains(requestUrl)||
                WXMP_URL.contains(requestUrl)||
                StrUtil.contains(requestUrl,FILE_URL))
        {
            return true;
        }

        if (!(handler instanceof HandlerMethod)) {
            log.info("未映射到方法,url:{}", request.getRequestURL());
            return preHandle(request, response, handler);
        }
        String tenantId = request.getHeader("tenantId");
        if (StringUtils.isBlank(tenantId)) {
            tenantId = request.getParameter("tenantId");
        }
        if (StringUtils.isBlank(tenantId) &&
                !StrUtil.contains(requestUrl,FILE_URL) &&
                !StrUtil.contains(requestUrl,ERROR_URL)) {
            throw new BadRequestException("租户信息不存在");
        }
        TenantContextHandler.setTenant(tenantId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        TenantContextHandler.clear();
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
