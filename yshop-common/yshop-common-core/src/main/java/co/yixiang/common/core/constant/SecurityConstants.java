package co.yixiang.common.core.constant;

/**
 * 权限相关通用常量
 *
 * @author yshop
 */
public class SecurityConstants
{
    /**
     * 令牌类型
     */
    public static final String BEARER_TOKEN_TYPE = "Bearer";

    /**
     * 授权token url
     */
    public static final String AUTH_TOKEN = "/oauth/token";

    /**
     * 注销token url
     */
    public static final String TOKEN_LOGOUT = "/token/logout";

    /**
     * 自定义登录URL
     */
    public static final String MOBILE_TOKEN_URL = "/app/token/login";

    /**
     * 用户ID字段
     */
    public static final String DETAILS_USER_ID = "id";

    /**
     * 用户名字段
     */
    public static final String DETAILS_USERNAME = "user_name";

    /**
     * 认证类型参数 key
     */
    public static final String  GRANT_TYPE = "grant_type";



    /**
     * 密码模式
     */
    public static final String PASSWORD = "password";

    /**
     * 登录类型
     */
    public static final String LOGIN_TYPE = "login_type";

    public static final String APP_LOGIN = "app_login";




}
