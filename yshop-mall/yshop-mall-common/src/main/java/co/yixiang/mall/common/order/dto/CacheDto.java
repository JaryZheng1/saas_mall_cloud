package co.yixiang.mall.common.order.dto;

import co.yixiang.mall.common.cart.vo.YxStoreCartQueryVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName CacheDto
 * @Author hupeng <610796224@qq.com>
 * @Date 2019/10/27
 **/
@Data
public class CacheDto implements Serializable {
    private List<YxStoreCartQueryVo> cartInfo;
    private PriceGroupDto priceGroup;
    private OtherDto other;
}
