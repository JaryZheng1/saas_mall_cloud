package co.yixiang.mall.common.user.dto;


import co.yixiang.mall.common.user.vo.YxSystemUserTaskQueryVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName TaskDto
 * @Author hupeng <610796224@qq.com>
 * @Date 2019/12/6
 **/
@Data
public class TaskDto implements Serializable {
    private List<YxSystemUserTaskQueryVo> list;
    private Integer reachCount;
    private List<YxSystemUserTaskQueryVo> task;
}
