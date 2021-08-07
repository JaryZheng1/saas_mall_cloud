package co.yixiang.upms.common.tools.utils;

import co.yixiang.upms.common.system.domain.Menu;
import co.yixiang.upms.common.system.dto.MenuTreeDto;
import co.yixiang.upms.common.system.dto.TreeNode;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yshop
 */
@UtilityClass
public class TreeUtil {

	/**
	 * 两层循环实现建树
	 * @param treeNodes 传入的树节点列表
	 * @return
	 */
	public <T extends TreeNode> List<T> build(List<T> treeNodes, Object root) {

		List<T> trees = new ArrayList<>();

		for (T treeNode : treeNodes) {

			if (root == treeNode.getPid()) {
				trees.add(treeNode);
			}

			for (T it : treeNodes) {
				if (it.getPid() == treeNode.getId()) {
					if (treeNode.getChildren() == null) {
						treeNode.setChildren(new ArrayList<>());
					}
					treeNode.add(it);
				}
			}
		}
		return trees;
	}

	/**
	 * 使用递归方法建树
	 * @param treeNodes
	 * @return
	 */
	public <T extends TreeNode> List<T> buildByRecursive(List<T> treeNodes, Object root) {
		List<T> trees = new ArrayList<T>();
		for (T treeNode : treeNodes) {
			if (root.equals(treeNode.getPid())) {
				trees.add(findChildren(treeNode, treeNodes));
			}
		}
		return trees;
	}

	/**
	 * 递归查找子节点
	 * @param treeNodes
	 * @return
	 */
	public <T extends TreeNode> T findChildren(T treeNode, List<T> treeNodes) {
		for (T it : treeNodes) {
			if (treeNode.getId().equals(it.getPid())) {
				if (treeNode.getChildren() == null) {
					treeNode.setChildren(new ArrayList<>());
				}
				treeNode.add(findChildren(it, treeNodes));
			}
		}
		return treeNode;
	}

	/**
	 * 通过sysMenu创建树形节点
	 * @param menus
	 * @param root
	 * @return
	 */
	public List<MenuTreeDto> buildTree(List<Menu> menus, Long root) {
		List<MenuTreeDto> trees = new ArrayList<>();
		MenuTreeDto node;
		for (Menu menu : menus) {
			node = new MenuTreeDto();
			node.setId(menu.getId());
			node.setPid(menu.getPid());
			node.setName(menu.getName());
			node.setPath(menu.getPath());
			node.setPermission(menu.getPermission());
			node.setComponent(menu.getComponent());
			node.setComponentName(menu.getComponentName());
			node.setCache(menu.getCache());
			node.setHidden(menu.getHidden());
			node.setIFrame(menu.getIFrame());
			node.setIcon(menu.getIcon());
			node.setType(menu.getType());
			node.setSort(menu.getSort());
			trees.add(node);
		}
		return TreeUtil.build(trees, root);
	}

}
