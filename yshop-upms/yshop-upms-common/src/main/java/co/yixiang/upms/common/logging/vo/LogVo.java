package co.yixiang.upms.common.logging.vo;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LogVo implements Serializable {

    private static final long serialVersionUID = 1L;
    private String username;
    private String ip;
    private co.yixiang.upms.common.logging.domain.Log log;
    private Long uid;
}
