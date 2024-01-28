/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.biz.controller.admin.mall;

import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.core.utils.ShopKeyUtils;
import co.yixiang.common.core.utils.location.GetTencentLocationVO;
import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.biz.service.admin.mall.service.YxSystemStoreService;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.mall.common.shop.domain.YxSystemStore;
import co.yixiang.mall.common.shop.dto.YxSystemStoreDto;
import co.yixiang.mall.common.shop.dto.YxSystemStoreQueryCriteria;
import co.yixiang.mall.common.utils.LocationUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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
import java.util.ArrayList;
import java.util.Arrays;
/**
* @author hupeng
* @date 2020-03-03
*/
@Api(tags = "门店管理")
@RestController
@RequestMapping("/yxSystemStore")
public class SystemStoreController {

    private final RedisUtils redisUtils;
    private final YxSystemStoreService yxSystemStoreService;
    private final IGenerator generator;
    public SystemStoreController(YxSystemStoreService yxSystemStoreService, IGenerator generator,RedisUtils redisUtils) {
        this.yxSystemStoreService = yxSystemStoreService;
        this.generator = generator;
        this.redisUtils=redisUtils;
    }


    @Log("所有门店")
    @ApiOperation("所有门店")
    @GetMapping(value = "/all")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:list')")
    public ResponseEntity<Object>  getAll(YxSystemStoreQueryCriteria criteria) {
        return new ResponseEntity<>(yxSystemStoreService.queryAll(criteria),HttpStatus.OK);
    }

    @Log("导出数据")
    @ApiOperation("导出数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:list')")
    public void download(HttpServletResponse response, YxSystemStoreQueryCriteria criteria) throws IOException {
        yxSystemStoreService.download(generator.convert(yxSystemStoreService.queryAll(criteria), YxSystemStoreDto.class), response);
    }

    @GetMapping
    @Log("查询门店")
    @ApiOperation("查询门店")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:list')")
    public ResponseEntity<Object> getYxSystemStores(YxSystemStoreQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yxSystemStoreService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @PostMapping(value = "/getL")
    @Log("获取经纬度")
    @ApiOperation("获取经纬度")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:getl')")
    public ResponseEntity<GetTencentLocationVO> create(@Validated @RequestBody String jsonStr) {
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        String addr = jsonObject.getString("addr");
        String key = redisUtils.getY(ShopKeyUtils.getTengXunMapKey(TenantContextHandler.getTenantId()));
        GetTencentLocationVO locationVO = LocationUtils.getLocation(addr,key);
        if(locationVO.getStatus()!=0){
            throw new BadRequestException(locationVO.getMessage());
        }
        return new ResponseEntity<>(locationVO, HttpStatus.CREATED);
    }


    @PostMapping
    @ForbidSubmit
    @Log("新增门店")
    @ApiOperation("新增门店")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody YxSystemStore resources){
        return new ResponseEntity<>(yxSystemStoreService.save(resources),HttpStatus.CREATED);
    }


    @PutMapping
    @ForbidSubmit
    @Log("修改门店")
    @ApiOperation("修改门店")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody YxSystemStore resources){
        yxSystemStoreService.saveOrUpdate(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @ForbidSubmit
    @Log("删除门店")
    @ApiOperation("删除门店")
    @PreAuthorize("hasAnyAuthority('yxSystemStore:del')")
    @DeleteMapping
    public ResponseEntity<Object> deleteAll(@RequestBody Integer[] ids) {
        yxSystemStoreService.removeByIds(new ArrayList<>(Arrays.asList(ids)));
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
