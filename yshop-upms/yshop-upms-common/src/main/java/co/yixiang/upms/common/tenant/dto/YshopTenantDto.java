/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.upms.common.tenant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.sql.Timestamp;

/**
* @author Bug
* @date 2021-07-03
*/
@Data
public class YshopTenantDto implements Serializable {

    private Long id;

    /** 租户名称 */
    @NotBlank(message = "请填写租户名称")
    private String tenantName;

    /** 租户代码 */
    @NotBlank(message = "请填写租户代码")
    private String tenantCode;

    /** 管理员账号 */
    @NotBlank(message = "请填写管理员账号")
    private String userName;
    /** 管理员密码 */
    private String pwd;
    /** 描述 */
    private String remark;
    /** email */
    @NotBlank(message = "请填写邮箱")
    private String email;

    /** 创建日期 */
    private Timestamp createTime;

    private Timestamp updateTime;
}
