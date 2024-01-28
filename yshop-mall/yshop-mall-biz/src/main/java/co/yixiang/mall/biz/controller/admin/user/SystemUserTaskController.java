/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.mall.biz.controller.admin.user;

import co.yixiang.mall.biz.service.admin.user.service.YxSystemUserTaskService;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.mall.common.mall.domain.YxSystemUserTask;
import co.yixiang.mall.common.mall.dto.YxSystemUserTaskQueryCriteria;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import co.yixiang.common.log.annotation.Log;
/**
* @author hupeng
* @date 2019-12-04
*/
@Api(tags = "商城:用户任务管理")
@RestController
@RequestMapping
public class SystemUserTaskController {

    private final YxSystemUserTaskService yxSystemUserTaskService;

    public SystemUserTaskController(YxSystemUserTaskService yxSystemUserTaskService) {
        this.yxSystemUserTaskService = yxSystemUserTaskService;
    }

    @Log("查询用户任务")
    @ApiOperation(value = "查询用户任务")
    @GetMapping(value = "/yxSystemUserTask")
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMUSERTASK_ALL','YXSYSTEMUSERTASK_SELECT')")
    public ResponseEntity getYxSystemUserTasks(YxSystemUserTaskQueryCriteria criteria,
                                               Pageable pageable){
        Sort sort =  Sort.by(Sort.Direction.ASC, "level_id");
        Pageable pageableT = PageRequest.of(pageable.getPageNumber(),
                pageable.getPageSize(),
                sort);
        return new ResponseEntity(yxSystemUserTaskService.queryAll(criteria,pageableT),
                HttpStatus.OK);
    }

    @Log("新增用户任务")
    @ApiOperation(value = "新增用户任务")
    @PostMapping(value = "/yxSystemUserTask")
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMUSERTASK_ALL','YXSYSTEMUSERTASK_CREATE')")
    public ResponseEntity create(@Validated @RequestBody YxSystemUserTask resources){
        return new ResponseEntity(yxSystemUserTaskService.save(resources),HttpStatus.CREATED);
    }

    @ForbidSubmit
    @Log("修改用户任务")
    @ApiOperation(value = "修改用户任务")
    @PutMapping(value = "/yxSystemUserTask")
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMUSERTASK_ALL','YXSYSTEMUSERTASK_EDIT')")
    public ResponseEntity update(@Validated @RequestBody YxSystemUserTask resources){
        yxSystemUserTaskService.saveOrUpdate(resources);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }
    @ForbidSubmit
    @Log("删除用户任务")
    @ApiOperation(value = "删除用户任务")
    @DeleteMapping(value = "/yxSystemUserTask/{id}")
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMUSERTASK_ALL','YXSYSTEMUSERTASK_DELETE')")
    public ResponseEntity delete(@PathVariable Integer id){
        yxSystemUserTaskService.removeById(id);
        return new ResponseEntity(HttpStatus.OK);
    }
}
