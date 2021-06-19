package co.yixiang.common.tenant.interceptor;

import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.tenant.context.TenantContextHandler;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * 租户上下文处理程序拦截器
 *
 * @author lioncity
 * @date 2021/06/09
 */
@Slf4j
@NoArgsConstructor
public class TenantContextHandlerInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod)) {
            log.info("未映射到方法,url:{}", request.getRequestURL());
            return preHandle(request, response, handler);
        }
        String tenantId = request.getParameter("tenantId");

        if (StringUtils.isBlank(tenantId)) {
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
