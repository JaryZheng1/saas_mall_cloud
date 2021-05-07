/**
 * Copyright (C) 2018-2020
 * All rights reserved, Designed By www.yixiang.co

 */
package co.yixiang.weixin.biz.controller;


import co.yixiang.common.core.constant.ShopConstants;
import co.yixiang.common.core.exception.BadRequestException;
import co.yixiang.common.core.utils.OrderUtil;
import co.yixiang.common.core.annotation.ForbidSubmit;
import co.yixiang.weixin.biz.config.WxMpConfiguration;
import co.yixiang.weixin.biz.service.YxWechatMenuService;
import co.yixiang.weixin.common.domain.YxWechatMenu;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
* @author hupeng
* @date 2019-10-06
*/
@Api(tags = "商城:微信菜单")
@RestController
@RequestMapping
@SuppressWarnings("unchecked")
public class WechatMenuController {

    private final co.yixiang.weixin.biz.service.YxWechatMenuService YxWechatMenuService;

    public WechatMenuController(YxWechatMenuService YxWechatMenuService) {
        this.YxWechatMenuService = YxWechatMenuService;
    }

    @ApiOperation(value = "查询菜单")
    @GetMapping(value = "/YxWechatMenu")
    @PreAuthorize("hasAnyAuthority('admin','YxWechatMenu_ALL','YxWechatMenu_SELECT')")
    public ResponseEntity getYxWechatMenus(){
        return new ResponseEntity(YxWechatMenuService.getOne(new LambdaQueryWrapper<YxWechatMenu>()
                .eq(YxWechatMenu::getKey, ShopConstants.WECHAT_MENUS)),HttpStatus.OK);
    }

    @ForbidSubmit
    @ApiOperation(value = "创建菜单")
    @PostMapping(value = "/YxWechatMenu")
    @PreAuthorize("hasAnyAuthority('admin','YxWechatMenu_ALL','YxWechatMenu_CREATE')")
    public ResponseEntity create( @RequestBody String jsonStr){
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        String jsonButton = jsonObject.get("buttons").toString();
        YxWechatMenu YxWechatMenu = new YxWechatMenu();
        Boolean isExist = YxWechatMenuService.isExist(ShopConstants.WECHAT_MENUS);
        WxMenu menu = JSONObject.parseObject(jsonStr,WxMenu.class);

        WxMpService wxService = WxMpConfiguration.getWxMpService();
        if(isExist){
            YxWechatMenu.setKey(ShopConstants.WECHAT_MENUS);
            YxWechatMenu.setResult(jsonButton);
            YxWechatMenuService.saveOrUpdate(YxWechatMenu);
        }else {
            YxWechatMenu.setKey(ShopConstants.WECHAT_MENUS);
            YxWechatMenu.setResult(jsonButton);
            YxWechatMenu.setAddTime(OrderUtil.getSecondTimestampTwo());
            YxWechatMenuService.save(YxWechatMenu);
        }


        //创建菜单
        try {
            wxService.getMenuService().menuDelete();
            wxService.getMenuService().menuCreate(menu);
        } catch (WxErrorException e) {
            throw new BadRequestException(e.getMessage());
           // e.printStackTrace();
        }

        return new ResponseEntity(HttpStatus.OK);
    }




}
