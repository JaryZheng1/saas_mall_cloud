package co.yixiang.common.security.token;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Created by hupeng on 2020/9/25.
 * 手机验证码token
 */
public class PhoneAuthenticationToken extends MyAuthenticationToken {

    public PhoneAuthenticationToken(Object principal, Object credentials) {
        super(principal, credentials);
    }

    public PhoneAuthenticationToken(Object principal, Object credentials, Collection<? extends GrantedAuthority> authorities) {
        super(principal, credentials, authorities);
    }

}
