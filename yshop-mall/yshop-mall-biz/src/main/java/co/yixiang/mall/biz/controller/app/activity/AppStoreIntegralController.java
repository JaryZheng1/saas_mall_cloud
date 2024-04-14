package co.yixiang.mall.biz.controller.app.activity;

import co.yixiang.common.core.api.ApiResult;
import co.yixiang.mall.biz.service.admin.product.service.YxStoreProductService;
import co.yixiang.mall.common.product.param.YxStoreProductQueryParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 积分兑换前端控制器
 * @author yshop
 */
@Slf4j
@RestController
@RequestMapping
@Api(value = "积分兑换", tags = "营销:积分兑换")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AppStoreIntegralController {

    private final YxStoreProductService storeProductService;

    /**
     * 获取积分产品列表
     */
    @GetMapping("/products/integral")
    @ApiOperation(value = "获取积分产品列表",notes = "获取积分产品列表")
    public ApiResult<Object> goodsList(YxStoreProductQueryParam productQueryParam){
        Map<String, Object> map = storeProductService.getGoodsList(productQueryParam);
        Long total = (Long)map.get("total");
        Long totalPage = (Long)map.get("totalPage");
        return ApiResult.resultPage(total.intValue(),totalPage.intValue(),map.get("list"));
    }
}
