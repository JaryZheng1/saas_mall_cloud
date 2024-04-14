/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.controller.app.user;


import co.yixiang.common.core.api.ApiResult;
import co.yixiang.common.core.constant.SystemConfigConstants;
import co.yixiang.common.log.annotation.AppLog;
import co.yixiang.common.security.utils.SecurityUtils;
import co.yixiang.mall.biz.service.admin.activity.service.YxUserExtractService;
import co.yixiang.mall.biz.service.admin.mall.service.YxSystemConfigService;
import co.yixiang.mall.biz.service.admin.user.service.YxUserService;
import co.yixiang.mall.common.activity.param.UserExtParam;
import co.yixiang.mall.common.mall.domain.YxUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <p>
 * 用户提现 前端控制器
 * </p>
 *
 * @author hupeng
 * @since 2019-11-11
 */
@Slf4j
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Api(value = "用户提现", tags = "用户:用户提现", description = "用户提现")
public class AppUserExtractController {

    private final YxUserExtractService userExtractService;
    private final YxSystemConfigService systemConfigService;
    private final YxUserService yxUserService;

    /**
     * 提现参数
     */

    @GetMapping("/extract/bank")
    @ApiOperation(value = "提现参数",notes = "提现参数")
    public ApiResult<Object> bank(){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("commissionCount",yxUser.getBrokeragePrice());
        map.put("minPrice",systemConfigService.getData(SystemConfigConstants.USER_EXTRACT_MIN_PRICE));
        return ApiResult.ok(map);
    }


    /**
    * 用户提现
    */
    @AppLog(value = "用户提现", type = 1)
    @PostMapping("/extract/cash")
    @ApiOperation(value = "用户提现",notes = "用户提现")
    public ApiResult<String> addYxUserExtract(@Valid @RequestBody UserExtParam param){
        Long uid = SecurityUtils.getLoginUser().getId();
        YxUser yxUser = yxUserService.getById(uid);
        userExtractService.userExtract(yxUser,param);
        return ApiResult.ok("申请提现成功");
    }




}

