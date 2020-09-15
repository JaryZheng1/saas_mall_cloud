package co.yixiang.auth.handler;


import co.yixiang.common.security.domain.JwtUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import co.yixiang.common.core.constant.Constants;
import co.yixiang.common.core.utils.StringUtils;



/**
 * 认证成功处理
 * 
 * @author yshop
 */
@Component
public class AuthenticationSuccessEventHandler implements ApplicationListener<AuthenticationSuccessEvent>
{

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event)
    {
        Authentication authentication = (Authentication) event.getSource();
        if (StringUtils.isNotEmpty(authentication.getAuthorities())
                && authentication.getPrincipal() instanceof JwtUser)
        {
            JwtUser user = (JwtUser) authentication.getPrincipal();

            String username = user.getUsername();

            System.out.println("cc:"+user);

            //todo

        }
    }
}
