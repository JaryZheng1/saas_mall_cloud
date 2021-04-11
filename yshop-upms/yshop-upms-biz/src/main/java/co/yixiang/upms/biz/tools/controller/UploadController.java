/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.upms.biz.tools.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.constant.SystemConfigConstants;
import co.yixiang.common.core.enums.ShopCommonEnum;
import co.yixiang.common.oss.OssProperties;
import co.yixiang.common.oss.service.OssTemplate;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.mall.common.aop.ForbidSubmit;
import co.yixiang.upms.biz.tools.service.LocalStorageService;
import co.yixiang.upms.common.tools.domain.QiniuContent;
import co.yixiang.upms.common.tools.dto.LocalStorageDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * @author hupeng
 * @date 2020-01-09
 */
@Api(tags = "上传统一管理")
@RestController
@RequestMapping("/upload")
@SuppressWarnings("unchecked")
public class UploadController {

    private final LocalStorageService localStorageService;
    private final RedisUtils redisUtils;
    private final OssProperties ossProperties;
    private final OssTemplate minioTemplate;

    public UploadController(LocalStorageService localStorageService, RedisUtils redisUtils,
                            OssProperties ossProperties, OssTemplate minioTemplate) {
        this.localStorageService = localStorageService;
        this.redisUtils = redisUtils;
        this.ossProperties = ossProperties;
        this.minioTemplate = minioTemplate;
    }


    @ApiOperation("上传文件")
    @PostMapping
    @ForbidSubmit
    public ResponseEntity<Object> create(@RequestParam(defaultValue = "") String name,
                                         @RequestParam(defaultValue = "") String type,
                                         @RequestParam("file") MultipartFile[] files) {

        String localUrl = redisUtils.getY("admin_api_url")+ "/system";
        if(StrUtil.isBlank(type)){
            localUrl = redisUtils.getY("api_url") + "/system";
        }
        String mode = redisUtils.getY("file_store_mode");
        StringBuilder url = new StringBuilder();
        try {
            //存在走本地
            if (ShopCommonEnum.STORE_MODE_1.getValue().toString().equals(mode)) {
                if(StrUtil.isBlank(localUrl)){
                    throw new YshopException("本地上传,请先登陆系统配置后台/移动端API地址");
                }
                for (MultipartFile file : files) {
                    url = getStringBuilder(name, localUrl, url, file);
                }
            } else {//走七牛云
                for (MultipartFile file : files) {
                    String fileName = ossProperties.getBucketName() + IdUtil.simpleUUID() + StrUtil.DOT + FileUtil.extName(file.getOriginalFilename());
                    minioTemplate.putObject(ossProperties.getBucketName(), fileName, file.getInputStream());
                    String fileUrl = String.format(ossProperties.getCustomDomain(), fileName);

                    if ("".equals(url)) {
                        url = url.append(fileUrl);
                    }else{
                        url = url.append(","+fileUrl);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("errno", 0);
        map.put("link", url);
        return new ResponseEntity(map, HttpStatus.CREATED);
    }

    /**
     * 公共方法提取
     * @param name
     * @param localUrl
     * @param url
     * @param file
     * @return
     */
    private StringBuilder getStringBuilder(@RequestParam(defaultValue = "") String name, String localUrl, StringBuilder url, MultipartFile file) {
        LocalStorageDto localStorageDTO = localStorageService.create(name, file);
        if ("".equals(url.toString())) {
            url = url.append(localUrl + "/file/" + localStorageDTO.getType() + "/" + localStorageDTO.getRealName());
        } else {
            url = url.append(","+localUrl + "/file/" + localStorageDTO.getType() + "/" + localStorageDTO.getRealName());
        }
        return url;
    }


    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public ResponseEntity<Object> create(@RequestParam(defaultValue = "") String name,
                                         @RequestParam(defaultValue = "") String type,
                                         @RequestParam("file") MultipartFile file) {

        String localUrl = redisUtils.getY("admin_api_url")+ "/system";
        if(StrUtil.isBlank(type)){
            localUrl = redisUtils.getY("api_url") + "/system";
        }
        String mode = redisUtils.getY("file_store_mode");
        StringBuilder url = new StringBuilder();
        try {
            //存在走本地
            if (ShopCommonEnum.STORE_MODE_1.getValue().toString().equals(mode)) {
                if(StrUtil.isBlank(localUrl)){
                    throw new YshopException("本地上传,请先登陆系统配置后台/移动端API地址");
                }
                    url = getStringBuilder(name, localUrl, url, file);
            } else {//走七牛云
                String fileName = ossProperties.getBucketName() + IdUtil.simpleUUID() + StrUtil.DOT + FileUtil.extName(file.getOriginalFilename());
                minioTemplate.putObject(ossProperties.getBucketName(), fileName, file.getInputStream());
                String fileUrl = String.format(ossProperties.getCustomDomain(), fileName);

                if ("".equals(url)) {
                    url = url.append(fileUrl);
                }else{
                    url = url.append(","+fileUrl);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Map<String, Object> map = new HashMap<>(2);
        map.put("errno", 0);
        map.put("link", url);
        return new ResponseEntity(map, HttpStatus.CREATED);
    }

}
