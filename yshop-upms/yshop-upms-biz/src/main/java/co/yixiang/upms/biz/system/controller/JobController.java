/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.upms.biz.system.controller;


import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.upms.biz.config.DataScope;
import co.yixiang.upms.biz.system.service.JobService;
import co.yixiang.upms.common.system.domain.Job;
import co.yixiang.upms.common.system.dto.JobDto;
import co.yixiang.upms.common.system.dto.JobQueryCriteria;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import co.yixiang.common.log.annotation.Log;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
* @author hupeng
* @date 2019-03-29
*/
@Api(tags = "系统：岗位管理")
@RestController
@RequestMapping("/job")
public class JobController {

    private final JobService jobService;

    private final DataScope dataScope;

    private final IGenerator generator;

    private static final String ENTITY_NAME = "job";

    public JobController(JobService jobService, DataScope dataScope, IGenerator generator) {
        this.jobService = jobService;
        this.dataScope = dataScope;
        this.generator = generator;
    }

    @Log("导出岗位数据")
    @ApiOperation("导出岗位数据")
    @GetMapping(value = "/download")
    @PreAuthorize("hasAnyAuthority('admin','job:list')")
    public void download(HttpServletResponse response, JobQueryCriteria criteria) throws IOException {
        jobService.download(generator.convert(jobService.queryAll(criteria), JobDto.class), response);
    }

    @Log("查询岗位")
    @ApiOperation("查询岗位")
    @GetMapping
    @PreAuthorize("hasAnyAuthority('admin','job:list','user:list')")
    public ResponseEntity<Object> getJobs(JobQueryCriteria criteria, Pageable pageable){
        // 数据权限
        criteria.setDeptIds(dataScope.getDeptIds());
        return new ResponseEntity<>(jobService.queryAll(criteria, pageable), HttpStatus.OK);
    }

    @Log("新增岗位")
    @ApiOperation("新增岗位")
    @PostMapping
    @ForbidSubmit
    @PreAuthorize("hasAnyAuthority('admin','job:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody Job resources){
        if (resources.getId() != null) {
            throw new BadRequestException("A new "+ ENTITY_NAME +" cannot already have an ID");
        }
        resources.setDeptId(resources.getDept().getId());
        return new ResponseEntity<>(jobService.save(resources), HttpStatus.CREATED);
    }


   // @Log("修改岗位")
    @ApiOperation("修改岗位")
    @PutMapping
    @ForbidSubmit
    @PreAuthorize("hasAnyAuthority('admin','job:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody Job resources){
        resources.setDeptId(resources.getDept().getId());
        jobService.saveOrUpdate(resources);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    @Log("删除岗位")
    @ApiOperation("删除岗位")
    @DeleteMapping
    @ForbidSubmit
    @PreAuthorize("hasAnyAuthority('admin','job:del')")
    public ResponseEntity<Object> delete(@RequestBody Set<Long> ids){
        try {
            jobService.removeByIds(ids);
        }catch (Throwable e){
            throw new BadRequestException( "所选岗位存在用户关联，请取消关联后再试");
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
