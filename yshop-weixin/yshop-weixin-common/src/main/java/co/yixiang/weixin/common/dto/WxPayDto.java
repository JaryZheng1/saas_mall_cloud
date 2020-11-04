package co.yixiang.weixin.common.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class WxPayDto {

    private Map<String, Object> map;
    private String orderId;
    private Long uid;
    private String payType;
    private String from;
    private OrderExtendDto orderDTO;
}
