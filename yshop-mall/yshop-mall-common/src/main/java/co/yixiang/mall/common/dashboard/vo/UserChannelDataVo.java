package co.yixiang.mall.common.dashboard.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value="UserChannelDataVo对象", description="用户渠道数据对象")
public class UserChannelDataVo implements Serializable {

    private static final long serialVersionUID = 3L;

    @ApiModelProperty(value = "h5,ios,routine,wechat")
    private String channel;

    @ApiModelProperty(value = "数量")
    private Integer num;
}
