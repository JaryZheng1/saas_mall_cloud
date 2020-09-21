package co.yixiang.mall.biz.app.modules.user.param;

import co.yixiang.mall.biz.app.common.param.QueryParam;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 设置用户等级表 查询参数对象
 * </p>
 *
 * @author hupeng
 * @date 2019-12-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value="YxSystemUserLevelQueryParam对象", description="设置用户等级表查询参数")
public class YxSystemUserLevelQueryParam extends QueryParam {
    private static final long serialVersionUID = 1L;
}
