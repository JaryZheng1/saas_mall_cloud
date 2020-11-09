package co.yixiang.weixin.common.weixin.vo;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;


/**
 * @ClassName 登陆LoginDTO
 * @Author hupeng <610796224@qq.com>
 * @Date 2020/05/02
 **/
@Getter
@Setter
public class LoginParam {

    @NotBlank(message = "code参数缺失")
    private String code;

    private String spread;

    private String encryptedData;

    private String iv;
}
