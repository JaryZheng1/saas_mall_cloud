package co.yixiang.common.security.feign;

import cn.hutool.core.util.ObjectUtil;
import co.yixiang.common.tenant.context.TenantContextHandler;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;
import org.springframework.stereotype.Component;
import co.yixiang.common.core.constant.SecurityConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * feign 请求拦截器
 *
 * @author yshop
 */
@Component
public class OAuth2FeignRequestInterceptor implements RequestInterceptor
{
    @Override
    public void apply(RequestTemplate requestTemplate)
    {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        String tenantId = TenantContextHandler.getTenantId();

        if (ObjectUtil.isNotNull(tenantId)) {
            requestTemplate.header(SecurityConstants.DETAILS_TENANT_ID,tenantId);
        }
        requestTemplate.removeHeader(HttpHeaders.CONTENT_LENGTH);

        if (authentication != null && authentication.getDetails() instanceof OAuth2AuthenticationDetails)
        {
            OAuth2AuthenticationDetails dateils = (OAuth2AuthenticationDetails) authentication.getDetails();
            requestTemplate.header(HttpHeaders.AUTHORIZATION,
                    String.format("%s %s", SecurityConstants.BEARER_TOKEN_TYPE, dateils.getTokenValue()));
        }
    }
}
