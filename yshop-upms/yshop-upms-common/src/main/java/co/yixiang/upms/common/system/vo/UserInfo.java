package co.yixiang.upms.common.system.vo;


//import co.yixiang.upms.common.system.domain.SysUser;

import co.yixiang.upms.common.system.dto.UserDto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Set;

/**
 * 用户信息
 *
 * @author yshop
 */
@Getter
@Setter
@ToString
public class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户基本信息
     */
    private UserDto UserDto;

    /**
     * 权限标识集合
     */
    private Set<String> permissions;


}
