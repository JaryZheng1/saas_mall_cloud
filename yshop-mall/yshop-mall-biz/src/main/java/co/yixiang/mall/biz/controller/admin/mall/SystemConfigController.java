/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.controller.admin.mall;

import cn.hutool.core.util.ObjectUtil;
import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.constant.SystemConfigConstants;
import co.yixiang.common.log.annotation.Log;
import co.yixiang.common.redis.utils.RedisUtils;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.biz.service.admin.mall.service.YxSystemConfigService;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.mall.common.shop.domain.YxSystemConfig;
import co.yixiang.mall.common.shop.dto.YxSystemConfigQueryCriteria;
import co.yixiang.weixin.common.weixin.feign.RemoteWeixinService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
/**
* @author hupeng
* @date 2019-10-10
*/
@Api(tags = "商城:配置管理")
@RestController
@RequestMapping
public class SystemConfigController {

    private final YxSystemConfigService yxSystemConfigService;
    private final RemoteWeixinService weixinService;
    private final RedisUtils redisUtils;
    public SystemConfigController(YxSystemConfigService yxSystemConfigService, RemoteWeixinService weixinService, RedisUtils redisUtils) {
        this.yxSystemConfigService = yxSystemConfigService;
        this.weixinService = weixinService;
        this.redisUtils = redisUtils;
    }

    @Log("查询")
    @ApiOperation(value = "查询")
    @GetMapping(value = "/yxSystemConfig")
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMCONFIG_ALL','YXSYSTEMCONFIG_SELECT')")
    public ResponseEntity getYxSystemConfigs(YxSystemConfigQueryCriteria criteria, Pageable pageable){
        return new ResponseEntity<>(yxSystemConfigService.queryAll(criteria,pageable),HttpStatus.OK);
    }

    @ForbidSubmit
    @Log("新增或修改")
    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/yxSystemConfig")
    @CacheEvict(cacheNames = ShopConstants.YSHOP_REDIS_INDEX_KEY,allEntries = true)
    @PreAuthorize("hasAnyAuthority('admin','YXSYSTEMCONFIG_ALL','YXSYSTEMCONFIG_CREATE')")
    public ResponseEntity create(@RequestBody String jsonStr){
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        jsonObject.forEach(
                (key,value)->{
                    YxSystemConfig yxSystemConfig = yxSystemConfigService.getOne(new LambdaQueryWrapper<YxSystemConfig>()
                            .eq(YxSystemConfig::getMenuName,key));
                    YxSystemConfig yxSystemConfigModel = new YxSystemConfig();
                    yxSystemConfigModel.setMenuName(key);
                    yxSystemConfigModel.setValue(value.toString());
                    //重新配置微信相关
                    if(SystemConfigConstants.WECHAT_APPID.equals(key)){
                        weixinService.refreshAllWxConfig();
                    }
                    if(SystemConfigConstants.WXPAY_MCHID.equals(key) || SystemConfigConstants.WXAPP_APPID.equals(key)){
                        weixinService.refreshWxPayConfig();
                    }
                    String tenantId = TenantContextHandler.getTenantId();
                    if(SystemConfigConstants.EXP_APPID.equals(key)){
                        redisUtils.del(tenantId + ":" +ShopConstants.YSHOP_EXPRESS_SERVICE);
                    }
                    redisUtils.set(tenantId + ":" + key,value.toString(),0);
                    if(ObjectUtil.isNull(yxSystemConfig)){
                        yxSystemConfigService.save(yxSystemConfigModel);
                    }else{
                        yxSystemConfigModel.setId(yxSystemConfig.getId());
                        yxSystemConfigService.saveOrUpdate(yxSystemConfigModel);
                    }
                }
        );

        return new ResponseEntity(HttpStatus.CREATED);
    }

    /**
     * 根据key获取配置信息
     * @param name
     * @return
     */
    @GetMapping("/yxSystemConfig/getData")
    public String getData(@RequestParam String name) {
        return yxSystemConfigService.getData(name);
    }


}
