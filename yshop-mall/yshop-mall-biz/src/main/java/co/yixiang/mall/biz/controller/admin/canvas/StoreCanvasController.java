/**
* Copyright (C) 2018-2021
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.biz.controller.admin.canvas;

import co.yixiang.common.log.annotation.Log;
import co.yixiang.mall.biz.service.admin.canvas.service.StoreCanvasService;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.mall.common.canvas.domain.StoreCanvas;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
* @author yshop
* @date 2021-02-01
*/
@AllArgsConstructor
@Api(tags = "画布管理")
@RestController
@RequestMapping("/canvas")
public class StoreCanvasController {

    private final StoreCanvasService storeCanvasService;


    @PostMapping("/saveCanvas")
    @Log("新增或修改画布")
    @ForbidSubmit
    @ApiOperation("新增或修改画布")
    public ResponseEntity<Object> create(@Validated @RequestBody StoreCanvas resources){
        return new ResponseEntity<>(storeCanvasService.saveOrUpdate(resources),HttpStatus.CREATED);
    }


    @GetMapping("/getCanvas")
    @ApiOperation(value = "读取画布数据")
    public ResponseEntity<StoreCanvas> getCanvas(StoreCanvas storeCanvas){
        StoreCanvas canvas = storeCanvasService.lambdaQuery().eq(StoreCanvas::getTerminal, storeCanvas.getTerminal()).one();
        return new ResponseEntity<>(canvas,HttpStatus.OK);
    }

    @Log("删除画布")
    @ApiOperation("删除画布")
    @ForbidSubmit
    @DeleteMapping
    public ResponseEntity<Object> deleteAll(@RequestBody Long[] ids) {
        Arrays.asList(ids).forEach(id->{
            storeCanvasService.removeById(id);
        });
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
