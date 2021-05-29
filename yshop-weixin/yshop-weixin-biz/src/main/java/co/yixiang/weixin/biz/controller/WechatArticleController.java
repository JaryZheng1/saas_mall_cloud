/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.weixin.biz.controller;

import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.weixin.biz.service.WechatArticleService;
import co.yixiang.weixin.biz.service.YxArticleService;
import co.yixiang.weixin.common.domain.YxArticle;
import co.yixiang.weixin.common.dto.YxArticleDto;
import co.yixiang.weixin.common.dto.YxArticleQueryCriteria;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
* @author hupeng
* @date 2019-10-07
*/
@Api(tags = "商城:微信图文管理")
@RestController
@RequestMapping
public class WechatArticleController {

    private final YxArticleService yxArticleService;
    private final WechatArticleService wechatArticleService;

    public WechatArticleController(YxArticleService yxArticleService,WechatArticleService wechatArticleService) {
        this.yxArticleService = yxArticleService;
        this.wechatArticleService = wechatArticleService;
    }

    @ApiOperation(value = "查询单条信息")
    @GetMapping(value = "/yxArticle/info/{id}")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_GET')")
    public ResponseEntity getInfo(@PathVariable Integer id){
        return new ResponseEntity<>(yxArticleService.getById(id),HttpStatus.OK);
    }

    @ApiOperation(value = "查询")
    @GetMapping(value = "/yxArticle")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_SELECT')")
    public ResponseEntity getYxArticles(YxArticleQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yxArticleService.queryAll(criteria,pageable),HttpStatus.OK);
    }


    @ApiOperation(value = "新增")
    @PostMapping(value = "/yxArticle")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_CREATE')")
    public ResponseEntity create(@Validated @RequestBody YxArticle resources){
        return new ResponseEntity<>(yxArticleService.save(resources),HttpStatus.CREATED);
    }


    @ApiOperation(value = "修改")
    @PutMapping(value = "/yxArticle")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_EDIT')")
    public ResponseEntity update(@Validated @RequestBody YxArticle resources){
        yxArticleService.saveOrUpdate(resources);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }

    @ForbidSubmit
    @ApiOperation(value = "删除")
    @DeleteMapping(value = "/yxArticle/{id}")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_DELETE')")
    public ResponseEntity delete(@PathVariable Integer id){
        yxArticleService.removeById(id);
        return new ResponseEntity(HttpStatus.OK);
    }

    @ForbidSubmit
    @ApiOperation(value = "发布文章")
    @GetMapping(value = "/yxArticle/publish/{id}")
    @PreAuthorize("hasAnyAuthority('admin','YXARTICLE_ALL','YXARTICLE_DELETE')")
    public ResponseEntity publish(@PathVariable Integer id)  throws Exception{
        YxArticleDto yxArticleDTO= new YxArticleDto();
        YxArticle yxArticle = yxArticleService.getById(id);
        BeanUtils.copyProperties(yxArticle,yxArticleDTO);
        wechatArticleService.publish(yxArticleDTO);
        return new ResponseEntity(HttpStatus.OK);
    }

}
