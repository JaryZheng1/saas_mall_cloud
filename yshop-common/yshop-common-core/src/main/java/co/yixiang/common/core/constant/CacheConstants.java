package co.yixiang.common.core.constant;

/**
 * 缓存的key 常量
 *
 * @author yshop
 */
public class CacheConstants
{
    /**
     * oauth 缓存前缀
     */
    public static final String OAUTH_ACCESS = "oauth:access:";

    /**
     * oauth 客户端信息
     */
    public static final String CLIENT_DETAILS_KEY = "oauth:client:details";

    /** 商品浏览量（每日） */
    public static final String PRO_PAGE_VIEW_KEY = "dashboard:product:page_view:";

    /** 商品加购量（每日） */
    public static final String PRO_ADD_CART_KEY = "dashboard:product:add_cart:";
    /** 商品浏览量/某个商品 */
    public static final String PRO_PRO_PAGE_VIEW_KEY = "dashboard:product:pro_page_view:{}:{}";
    /** 商品加购量/某个商品 */
    public static final String PRO_PRO_ADD_CART_KEY = "dashboard:product:pro_add_cart:{}:{}";
}
