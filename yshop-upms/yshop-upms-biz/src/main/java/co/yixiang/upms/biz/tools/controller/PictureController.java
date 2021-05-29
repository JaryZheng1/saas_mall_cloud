package co.yixiang.upms.biz.tools.controller;///**
// * Copyright (C) 2018-2021
// * All rights reserved, Designed By www.yixiang.co
//
// */
//package co.yixiang.upms.common.tools.controller;
//
//import co.yixiang.common.mproot.dozer.service.IGenerator;
//import co.yixiang.common.security.utils.SecurityUtils;
//import co.yixiang.upms.common.tools.domain.Picture;
//import co.yixiang.upms.common.tools.dto.PictureDto;
//import co.yixiang.upms.common.tools.dto.PictureQueryCriteria;
//import co.yixiang.upms.common.tools.service.PictureService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//import javax.servlet.http.HttpServletResponse;
//import java.io.IOException;
//
///**
// * @author hupeng
// * @date 2018/09/20 14:13:32
// */
//@RestController
//@RequestMapping("/api/pictures")
//@Api(tags = "工具：免费图床管理")
//public class PictureController {
//    private final IGenerator generator;
//    private final PictureService pictureService;
//
//    public PictureController(IGenerator generator, PictureService pictureService) {
//        this.generator = generator;
//        this.pictureService = pictureService;
//    }
//
//    @Log("查询图片")
//    @PreAuthorize("hasAnyAuthority('pictures:list')")
//    @GetMapping
//    @ApiOperation("查询图片")
//    public ResponseEntity<Object> getRoles(PictureQueryCriteria criteria, Pageable pageable){
//        return new ResponseEntity<>(pictureService.queryAll(criteria,pageable), HttpStatus.OK);
//    }
//
//    @Log("导出数据")
//    @ApiOperation("导出数据")
//    @GetMapping(value = "/download")
//    @PreAuthorize("hasAnyAuthority('pictures:list')")
//    public void download(HttpServletResponse response, PictureQueryCriteria criteria) throws IOException {
//        pictureService.download(generator.convert(pictureService.queryAll(criteria), PictureDto.class), response);
//    }
//
//    @Log("上传图片")
//    @PreAuthorize("hasAnyAuthority('pictures:add')")
//    @PostMapping
//    @ApiOperation("上传图片")
//    public ResponseEntity<Object> upload(@RequestParam MultipartFile file){
//        String userName = SecurityUtils.getUsername();
//        Picture picture = pictureService.upload(file,userName);
//        return new ResponseEntity<>(picture, HttpStatus.OK);
//    }
//
//    @Log("同步图床数据")
//    @ApiOperation("同步图床数据")
//    @PostMapping(value = "/synchronize")
//    public ResponseEntity<Object> synchronize(){
//        pictureService.synchronize();
//        return new ResponseEntity<>(HttpStatus.OK);
//    }
//
//    @Log("多选删除图片")
//    @ApiOperation("多选删除图片")
//    @PreAuthorize("hasAnyAuthority('pictures:del')")
//    @DeleteMapping
//    public ResponseEntity<Object> deleteAll(@RequestBody Long[] ids) {
//        pictureService.deleteAll(ids);
//        return new ResponseEntity<>(HttpStatus.OK);
//    }
//}
