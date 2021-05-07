/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.shop.controller;

import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.mproot.domain.PageResult;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.mall.biz.product.service.YxStoreProductRelationService;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.mall.common.product.domain.YxStoreProductRelation;
import co.yixiang.mall.common.product.dto.YxStoreProductRelationDto;
import co.yixiang.mall.common.product.dto.YxStoreProductRelationQueryCriteria;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
/**
 * @author hupeng
 * @date 2020-09-03
 */
@AllArgsConstructor
@Api(tags = "ProductRelation管理")
@RestController
@RequestMapping("/yxStoreProductRelation")
public class YxStoreProductRelationController {

    private final YxStoreProductRelationService yxStoreProductRelationService;
    private final IGenerator generator;


    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreProductRelation:list')")
    public void download(HttpServletResponse response, YxStoreProductRelationQueryCriteria criteria) throws IOException {
        yxStoreProductRelationService.download(generator.convert(yxStoreProductRelationService.queryAll(criteria), YxStoreProductRelationDto.class), response);
    }

    @GetMapping
    @Log("查询ProductRelation")
    @ApiOperation("查询ProductRelation")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreProductRelation:list')")
    public ResponseEntity<PageResult<YxStoreProductRelationDto>> getYxStoreProductRelations(YxStoreProductRelationQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yxStoreProductRelationService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping
    @ForbidSubmit
    @Log("新增ProductRelation")
    @ApiOperation("新增ProductRelation")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreProductRelation:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody YxStoreProductRelation resources){
        return new ResponseEntity<>(yxStoreProductRelationService.save(resources),HttpStatus.CREATED);
    }

    @PutMapping
    @ForbidSubmit
    @Log("修改ProductRelation")
    @ApiOperation("修改ProductRelation")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreProductRelation:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody YxStoreProductRelation resources){
        yxStoreProductRelationService.updateById(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @ForbidSubmit
    @Log("删除ProductRelation")
    @ApiOperation("删除ProductRelation")
    @PreAuthorize("hasAnyAuthority('admin','yxStoreProductRelation:del')")
    @DeleteMapping
    public ResponseEntity<Object> deleteAll(@RequestBody Long[] ids) {
        Arrays.asList(ids).forEach(id->{
            yxStoreProductRelationService.removeById(id);
        });
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
