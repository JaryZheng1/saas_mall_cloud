/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.upms.biz.tenant.controller;
import java.util.Arrays;

import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.upms.common.tenant.domain.YshopTenant;
import co.yixiang.upms.common.tenant.dto.YshopTenantDto;
import co.yixiang.upms.common.tenant.dto.YshopTenantQueryCriteria;
import lombok.AllArgsConstructor;
import co.yixiang.upms.biz.tenant.service.YshopTenantService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.*;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
/**
* @author Bug
* @date 2021-07-03
*/
@AllArgsConstructor
@Api(tags = "租户管理管理")
@RestController
@RequestMapping("/yshopTenant")
public class YshopTenantController {

    private final PasswordEncoder passwordEncoder;
    private final YshopTenantService yshopTenantService;
    private final IGenerator generator;


    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('admin','yshopTenant:list')")
    public void download(HttpServletResponse response, YshopTenantQueryCriteria criteria) throws IOException {
        yshopTenantService.download(generator.convert(yshopTenantService.queryAll(criteria), YshopTenantDto.class), response);
    }

    @GetMapping
    @Log("查询租户管理")
    @ApiOperation("查询租户管理")
    @PreAuthorize("hasAnyAuthority('admin','yshopTenant:list')")
    public ResponseEntity<PageResult<YshopTenantDto>> getYshopTenants(YshopTenantQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yshopTenantService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @Log("新增租户管理")
    @ApiOperation("新增租户管理")
    @PreAuthorize("hasAnyAuthority('admin','yshopTenant:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody YshopTenantDto resources){
        resources.setPwd(passwordEncoder.encode(resources.getPwd()));
        yshopTenantService.saveTenantInfo(resources);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PutMapping
    @ForbidSubmit
    @Log("修改租户管理")
    @ApiOperation("修改租户管理")
    @PreAuthorize("hasAnyAuthority('admin','yshopTenant:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody YshopTenant resources){
        yshopTenantService.updateById(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @ForbidSubmit
    @Log("删除租户管理")
    @ApiOperation("删除租户管理")
    @PreAuthorize("hasAnyAuthority('admin','yshopTenant:del')")
    @DeleteMapping
    public ResponseEntity<Object> deleteAll(@RequestBody Long[] ids) {
        Arrays.asList(ids).forEach(id->{
            yshopTenantService.removeById(id);
        });
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
