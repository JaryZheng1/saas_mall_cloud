/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.upms.biz.tenant.service.impl;

import cn.hutool.core.collection.CollUtil;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.core.exception.EntityExistException;
import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.upms.biz.system.mapper.RolesDeptsMapper;
import co.yixiang.upms.biz.system.mapper.RolesMenusMapper;
import co.yixiang.upms.biz.system.mapper.SysUserMapper;
import co.yixiang.upms.biz.system.mapper.UsersRolesMapper;
import co.yixiang.upms.biz.system.service.MenuService;
import co.yixiang.upms.common.system.domain.*;
import co.yixiang.upms.common.system.dto.MenuDto;
import co.yixiang.upms.common.tenant.domain.YshopTenant;
import co.yixiang.upms.common.tenant.dto.YshopTenantDto;
import co.yixiang.upms.common.tenant.dto.YshopTenantQueryCriteria;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.AllArgsConstructor;
import com.github.pagehelper.PageInfo;
import co.yixiang.upms.biz.tenant.service.YshopTenantService;
import co.yixiang.upms.biz.tenant.mapper.YshopTenantMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
// 默认不使用缓存
//import org.springframework.cache.annotation.CacheConfig;
//import org.springframework.cache.annotation.CacheEvict;
//import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;

import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import java.util.stream.Collectors;

/**
* @author Bug
* @date 2021-07-03
*/
@Service
@AllArgsConstructor
//@CacheConfig(cacheNames = "yshopTenant")
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class YshopTenantServiceImpl extends BaseServiceImpl<YshopTenantMapper, YshopTenant> implements YshopTenantService {

    private final IGenerator generator;
    private final RolesDeptsMapper rolesDeptsMapper;
    private final RolesMenusMapper rolesMenusMapper;
    private final SysUserMapper sysUserMapper;
    private final UsersRolesMapper usersRolesMapper;
    private final MenuService menuService;


    @Override
    //@Cacheable
    public PageResult<YshopTenantDto> queryAll(YshopTenantQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<YshopTenant> page = new PageInfo<>(queryAll(criteria));
        return generator.convertPageInfo(page,YshopTenantDto.class);
    }


    @Override
    //@Cacheable
    public List<YshopTenant> queryAll(YshopTenantQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(YshopTenant.class, criteria));
    }


    @Override
    public void download(List<YshopTenantDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (YshopTenantDto yshopTenant : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("租户名称", yshopTenant.getTenantName());
            map.put("租户代码", yshopTenant.getTenantCode());
            map.put("描述", yshopTenant.getRemark());
            map.put("创建日期", yshopTenant.getCreateTime());
            map.put(" updateTime",  yshopTenant.getUpdateTime());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveTenantInfo(YshopTenantDto tenantInfoDto) {
        int count=this.count(new LambdaQueryWrapper<YshopTenant>().eq(YshopTenant::getTenantCode,tenantInfoDto.getTenantCode()));
        if(count>0){
            throw new BadRequestException("当前租户编码已存在，请确认");
        }
        YshopTenant tenantInfo=generator.convert(tenantInfoDto,YshopTenant.class);
        this.save(tenantInfo);
        String tenantId = tenantInfo.getTenantCode();
        //新增菜单信息
        //baseMapper.inserTenantMenu(tenantId);

        List<Menu> menuList = menuService.list(new LambdaQueryWrapper<Menu>().ne(Menu::getId,269));


        List<MenuDto> menuDtoList = generator.convert(menuList, MenuDto.class);
        List<MenuDto> newMenuDtoList = menuDtoList.stream().filter(menuDto -> Objects.equals(0L, menuDto.getPid())).map(menuDto -> {
            buildMenuTree(menuDto, menuDtoList);
            return menuDto;
        }).collect(Collectors.toList());

        saveTenantMenu(newMenuDtoList,0L,tenantId);

        List<Long> menuIdList = baseMapper.getMenuIdListByTenantId(tenantId);
        //新增部门信息
        baseMapper.insertTenantDept(tenantId,tenantInfo.getTenantName());
        Long initDeptId = baseMapper.getDeptIdByTenantId(tenantId);
        //新增岗位信息
        baseMapper.insertTenantJob(tenantId,initDeptId);
        Long jobId = baseMapper.getJobIdByTenantId(tenantId);
        //新增角色信息
        baseMapper.insertTenantRole(tenantId);
        Long roleId = baseMapper.getRoleIdByTenantId(tenantId);

        //角色部门关联
        RolesDepts roleDept=new RolesDepts();
        roleDept.setRoleId(roleId);
        roleDept.setDeptId(initDeptId);
        roleDept.setTenantId(tenantId);
        rolesDeptsMapper.insert(roleDept);

        //角色菜单关联
        menuIdList.stream().forEach(menuId -> {
            RolesMenus rolesMenus = new RolesMenus();
            rolesMenus.setRoleId(roleId);
            rolesMenus.setMenuId(menuId);
            rolesMenus.setTenantId(tenantId);
            rolesMenusMapper.insert(rolesMenus);
        });

        //创建用户
        User tenantUserInfo = sysUserMapper.findByName(tenantInfoDto.getUserName());
        if(tenantUserInfo != null){
            throw new EntityExistException(User.class,"username",tenantInfoDto.getUserName());
        }
        //创建用户
        User tenantUserInfoEmail = sysUserMapper.findByEmail(tenantInfoDto.getEmail());
        if(tenantUserInfoEmail != null){
            throw new BadRequestException("当前用户邮箱已存在，请重新输入");
        }
        baseMapper.insertTenantUserInfo(tenantInfoDto.getEmail(),tenantInfoDto.getPwd(),tenantInfoDto.getUserName(),initDeptId,jobId,tenantId);

        UsersRoles usersRoles = new UsersRoles();
        usersRoles.setUserId(baseMapper.getUserIdByTenant(tenantId));
        usersRoles.setRoleId(roleId);
        usersRoles.setTenantId(tenantId);
        usersRolesMapper.insert(usersRoles);


    }

    /**
     * 保存新的租户菜单，维护成新的菜单
     * @param menuList 节点树
     * @param parent 上级
     */
    private void saveTenantMenu(List<MenuDto> menuList, Long parent, String tenantId) {

        for (MenuDto node : menuList) {
            Menu menu = new Menu();
            BeanUtils.copyProperties(node, menu, "pid,tenantId");
            menu.setPid(parent);
            menu.setTenantId(tenantId);
            // 插入菜单并返回id
            baseMapper.insertTenantMenus(menu);
            if (CollUtil.isNotEmpty(node.getChildren())) {
                saveTenantMenu(node.getChildren(), menu.getId(),tenantId);
            }
        }
    }

   void buildMenuTree(MenuDto menu,List<MenuDto> menuList){
        List<MenuDto> childrenList = menuList.stream().filter(menuDto->Objects.equals(menu.getId(),menuDto.getPid()))
                .map(menuDto -> {
                    buildMenuTree(menuDto,menuList);
                    return menuDto;
                }).collect(Collectors.toList());
        menu.setChildren(childrenList);
    }
}
