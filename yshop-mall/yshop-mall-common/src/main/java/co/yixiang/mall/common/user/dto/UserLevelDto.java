package co.yixiang.mall.common.user.dto;


import co.yixiang.mall.common.user.vo.YxSystemUserLevelQueryVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName UserLevelDto
 * @Author hupeng <610796224@qq.com>
 * @Date 2019/12/6
 **/
@Data
public class UserLevelDto implements Serializable {
    private List<YxSystemUserLevelQueryVo> list;
    private TaskDto task;
}
