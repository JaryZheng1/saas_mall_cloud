package co.yixiang.upms.common.logging.vo;

import lombok.Getter;
import lombok.Setter;
import org.aspectj.lang.ProceedingJoinPoint;

import java.io.Serializable;

@Getter
@Setter
public class LogVo implements Serializable {

    private String username;
    private String ip;
    private ProceedingJoinPoint joinPoint;
    private co.yixiang.upms.common.logging.domain.Log log;
    private Long uid;
}
