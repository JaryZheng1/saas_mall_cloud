package co.yixiang.common.tenant;

import co.yixiang.common.core.constant.ShopConstants;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.NullValue;
import net.sf.jsqlparser.expression.StringValue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import co.yixiang.common.tenant.context.TenantContextHandler;
import java.util.ArrayList;
import java.util.List;

/**
 * 多租户处理器
 *
 * @author Bug
 * @date 2021/06/09
 */
@Slf4j
public class YshopTenantHandler implements TenantLineHandler {

    /**
     * 多租户的数据表集合
     */
    public static final List<String> TENANT_TABLES = new ArrayList<>();
   private final TenantConfig tenantConfig;

    public YshopTenantHandler(TenantConfig tenantConfig) {
        this.tenantConfig = tenantConfig;
    }



    @Override
    public Expression getTenantId() {
        String tenant = TenantContextHandler.getTenantId();
        if (tenant != null) {
            return new StringValue(TenantContextHandler.getTenantId());
        }
        return new StringValue(ShopConstants.DEFAULT_TENANT_ID);
    }

    /**
     * 租户字段名
     * @return
     */
    @Override
    public String getTenantIdColumn() {
        return tenantConfig.getTenantIdColumn();
    }

    /**
     * 根据表名判断是否进行过滤
     * @param tableName
     * @return
     */
    @Override
    public boolean ignoreTable(String tableName) {
        return !TENANT_TABLES.stream().anyMatch((e) -> e.equalsIgnoreCase(tableName));
    }
}
