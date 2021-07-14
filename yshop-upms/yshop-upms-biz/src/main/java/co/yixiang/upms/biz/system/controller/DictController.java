/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.upms.biz.system.controller;


import co.yixiang.common.core.annotation.AnonymousAccess;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.upms.biz.system.service.DictService;
import co.yixiang.upms.common.system.domain.Dict;
import co.yixiang.upms.common.system.dto.DictDto;
import co.yixiang.upms.common.system.dto.DictQueryCriteria;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
* @author hupeng
* @date 2019-04-10
*/
@Api(tags = "系统：字典管理")
@RestController
@RequestMapping("/dict")
public class DictController {

    private final DictService dictService;
    private final IGenerator generator;

    private static final String ENTITY_NAME = "dict";

    public DictController(DictService dictService, IGenerator generator) {
        this.dictService = dictService;
        this.generator = generator;
    }

    @Log("导出字典数据")
    @ApiOperation("导出字典数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('admin','dict:list')")
    public void download(HttpServletResponse response, DictQueryCriteria criteria) throws IOException {
        dictService.download(generator.convert(dictService.queryAll(criteria), DictDto.class), response);
    }

    @AnonymousAccess
    //@Log("查询字典")
    @ApiOperation("查询字典")
    @GetMapping(value = "/all")
    //@PreAuthorize("hasAnyAuthority('admin','dict:list')")
    public ResponseEntity<Object> all(){
        return new ResponseEntity<>(dictService.queryAll(new DictQueryCriteria()), HttpStatus.OK);
    }

    @Log("查询字典")
    @ApiOperation("查询字典")
    @GetMapping
    @PreAuthorize("hasAnyAuthority('admin','dict:list')")
    public ResponseEntity<Object> getDicts(DictQueryCriteria resources, Pageable pageable){
        return new ResponseEntity<>(dictService.queryAll(resources,pageable), HttpStatus.OK);
    }

    @Log("新增字典")
    @ApiOperation("新增字典")
    @PostMapping
    @ForbidSubmit
    @PreAuthorize("hasAnyAuthority('admin','dict:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody Dict resources){
        if (resources.getId() != null) {
            throw new BadRequestException("A new "+ ENTITY_NAME +" cannot already have an ID");
        }
        return new ResponseEntity<>(dictService.save(resources), HttpStatus.CREATED);
    }

   // @Log("修改字典")
    @ApiOperation("修改字典")
    @PutMapping
    @ForbidSubmit
    @PreAuthorize("hasAnyAuthority('admin','dict:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody Dict resources){
        dictService.saveOrUpdate(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

   // @Log("删除字典")
    @ApiOperation("删除字典")
    @ForbidSubmit
    @DeleteMapping(value = "/{id}")
    @PreAuthorize("hasAnyAuthority('admin','dict:del')")
    public ResponseEntity<Object> delete(@PathVariable Long id){
        dictService.removeById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
