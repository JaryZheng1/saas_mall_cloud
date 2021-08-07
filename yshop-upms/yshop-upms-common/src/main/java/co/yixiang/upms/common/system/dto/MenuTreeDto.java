package co.yixiang.upms.common.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author yshop
 */
@Data
@ApiModel(value = "菜单树")
@EqualsAndHashCode(callSuper = true)
public class MenuTreeDto extends TreeNode implements Serializable {

	/**
	 * 菜单图标
	 */
	@ApiModelProperty(value = "菜单图标")
	private String icon;

	/**
	 * 菜单名称
	 */
	@ApiModelProperty(value = "菜单名称")
	private String name;

	/**
	 * 前端路由标识路径
	 */
	@ApiModelProperty(value = "前端路由标识路径")
	private String path;

	/**
	 * 路由缓存
	 */
	@ApiModelProperty(value = "路由缓存")
	private Boolean cache;

	@ApiModelProperty(value = "是否隐藏")
	private Boolean hidden;

	/**
	 * 权限编码
	 */
	@ApiModelProperty(value = "权限编码")
	private String permission;

	/**
	 * 菜单类型 （0菜单 1按钮）
	 */
	@ApiModelProperty(value = "菜单类型,0:菜单 1:按钮")
	private Integer type;

	/**
	 * 排序值
	 */
	@ApiModelProperty(value = "排序值")
	private Long sort;

	@ApiModelProperty(value = "组件")
	private String component;

	@ApiModelProperty(value = "组件名称")
	private String componentName;

	@ApiModelProperty(value = "租户code")
	private String tenantId;

	/** 是否外链 */
	@ApiModelProperty(value = "是否外链")
	private Boolean iFrame;

}
