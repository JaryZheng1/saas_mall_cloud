package co.yixiang.mall.common.dashboard.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value="UserTotalVo对象", description="用户总数据对象")
public class UserTotalVo implements Serializable {

    private static final long serialVersionUID = -6332062115310922579L;

    @ApiModelProperty(value = "累计用户数")
    private Integer userNum;

    @ApiModelProperty(value = "累计充值人数")
    private Integer rechargePeopleNum;

    @ApiModelProperty(value = "累计充值金额")
    private BigDecimal rechargeTotalAmount;

    @ApiModelProperty(value = "累计消费金额")
    private BigDecimal consumptionAmount;

}
