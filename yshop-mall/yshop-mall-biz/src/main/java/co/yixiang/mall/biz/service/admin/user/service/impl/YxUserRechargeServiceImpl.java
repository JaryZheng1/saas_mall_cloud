/**
 * Copyright (C) 2018-2021
 * All rights reserved, Designed By www.yixiang.co
 * 注意：
 * 本软件为www.yixiang.co开发研制，未经购买不得使用
 * 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
 * 一经发现盗用、分享等行为，将追究法律责任，后果自负
 */
package co.yixiang.mall.biz.service.admin.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import co.yixiang.common.core.api.YshopException;
import co.yixiang.common.core.enums.BillDetailEnum;
import co.yixiang.common.core.enums.OrderInfoEnum;
import co.yixiang.common.core.enums.PayTypeEnum;
import co.yixiang.common.core.event.TemplateBean;
import co.yixiang.common.core.event.TemplateEvent;
import co.yixiang.common.core.event.TemplateListenEnum;
import co.yixiang.common.core.utils.FileUtil;
import co.yixiang.common.mproot.common.service.impl.BaseServiceImpl;
import co.yixiang.common.mproot.common.utils.QueryHelpPlus;
import co.yixiang.common.mproot.dozer.service.IGenerator;
import co.yixiang.common.tenant.context.TenantContextHandler;
import co.yixiang.mall.biz.service.admin.user.service.YxUserRechargeService;
import co.yixiang.mall.biz.service.admin.user.mapper.UserMapper;
import co.yixiang.mall.biz.service.admin.user.mapper.UserRechargeMapper;
import co.yixiang.mall.biz.service.admin.user.service.YxUserBillService;
import co.yixiang.mall.common.mall.domain.YxUser;
import co.yixiang.mall.common.mall.domain.YxUserRecharge;
import co.yixiang.mall.common.mall.dto.YxUserRechargeDto;
import co.yixiang.mall.common.mall.dto.YxUserRechargeQueryCriteria;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;


/**
* @author hupeng
* @date 2020-05-12
*/
@SuppressWarnings("unchecked")
@Service
@Transactional(propagation = Propagation.SUPPORTS, readOnly = true, rollbackFor = Exception.class)
public class YxUserRechargeServiceImpl extends BaseServiceImpl<UserRechargeMapper, YxUserRecharge> implements YxUserRechargeService {
    @Autowired
    private IGenerator generator;

    @Autowired
    private UserRechargeMapper yxUserRechargeMapper;
    @Autowired
    private YxUserBillService billService;

    @Autowired
    private UserMapper yxUserMapper;

    @Autowired
    private ApplicationEventPublisher publisher;


    @Override
    public void updateRecharge(YxUserRecharge userRecharge) {
        YxUser user = yxUserMapper.selectById(userRecharge.getUid());

        //修改状态
        userRecharge.setPaid(OrderInfoEnum.PAY_STATUS_1.getValue());
        userRecharge.setPayTime(new Date());
        yxUserRechargeMapper.updateById(userRecharge);

        //最终充值金额
        BigDecimal newPrice = NumberUtil.add(userRecharge.getPrice(),user.getNowMoney());
        newPrice = newPrice.add(userRecharge.getGivePrice());


        //增加流水
        billService.income(userRecharge.getUid(),"用户余额充值", BillDetailEnum.CATEGORY_1.getValue(),
                BillDetailEnum.TYPE_1.getValue(),userRecharge.getPrice().doubleValue(),newPrice.doubleValue(),
                "成功充值余额"+userRecharge.getPrice(),userRecharge.getId().toString());


        //update 余额
        user.setNowMoney(newPrice);
        yxUserMapper.updateById(user);

        //模板消息发布事件
        TemplateBean templateBean = TemplateBean.builder()
                .time(DateUtil.formatTime(userRecharge.getPayTime()))
                .price(userRecharge.getPrice().toString())
                .orderId(userRecharge.getOrderId())
                .uid(userRecharge.getUid())
                .templateType(TemplateListenEnum.TYPE_4.getValue())
                .tenantId(TenantContextHandler.getTenantId())
                .build();
        publisher.publishEvent(new TemplateEvent(this, templateBean));

    }

    @Override
    public YxUserRecharge getInfoByOrderId(String orderId) {
        YxUserRecharge userRecharge = new YxUserRecharge();
        userRecharge.setOrderId(orderId);

        return yxUserRechargeMapper.selectOne(Wrappers.query(userRecharge));
    }

    /**
     * 添加充值记录
     * @param user 用户
     * @param price 充值金额
     * @param paidPrice 赠送金额
     */
    @Override
    public String addRecharge(YxUser user,String price,String paidPrice) {
        if(StrUtil.isBlank(price) || StrUtil.isBlank(paidPrice)){
            throw new YshopException("参数非法");
        }
        YxUserRecharge yxUserRecharge = new YxUserRecharge();

        String orderSn = IdUtil.getSnowflake(0,0).nextIdStr();

        yxUserRecharge.setNickname(user.getNickname());
        yxUserRecharge.setOrderId(orderSn);
        yxUserRecharge.setUid(user.getUid());
        yxUserRecharge.setPrice(new BigDecimal(price));
        yxUserRecharge.setGivePrice(new BigDecimal(paidPrice));
        yxUserRecharge.setRechargeType(PayTypeEnum.WEIXIN.getValue());
        yxUserRecharge.setPaid(OrderInfoEnum.PAY_STATUS_0.getValue());

        yxUserRechargeMapper.insert(yxUserRecharge);

        return orderSn;

    }



    //==========================================================================//

    @Override
    //@Cacheable
    public Map<String, Object> queryAll(YxUserRechargeQueryCriteria criteria, Pageable pageable) {
        getPage(pageable);
        PageInfo<YxUserRecharge> page = new PageInfo<>(queryAll(criteria));
        Map<String, Object> map = new LinkedHashMap<>(2);
        map.put("content", generator.convert(page.getList(), YxUserRechargeDto.class));
        map.put("totalElements", page.getTotal());
        return map;
    }


    @Override
    //@Cacheable
    public List<YxUserRecharge> queryAll(YxUserRechargeQueryCriteria criteria){
        return baseMapper.selectList(QueryHelpPlus.getPredicate(YxUserRecharge.class, criteria));
    }


    @Override
    public void download(List<YxUserRechargeDto> all, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (YxUserRechargeDto yxUserRecharge : all) {
            Map<String,Object> map = new LinkedHashMap<>();
            map.put("充值用户UID", yxUserRecharge.getUid());
            map.put("订单号", yxUserRecharge.getOrderId());
            map.put("充值金额", yxUserRecharge.getPrice());
            map.put("充值类型", yxUserRecharge.getRechargeType());
            map.put("是否充值", yxUserRecharge.getPaid());
            map.put("充值支付时间", yxUserRecharge.getPayTime());
            map.put("退款金额", yxUserRecharge.getRefundPrice());
            map.put("昵称", yxUserRecharge.getNickname());
            list.add(map);
        }
        FileUtil.downloadExcel(list, response);
    }

    @Override
    public Integer getRechargeOrderNumByDate(String date) {
        LambdaQueryWrapper<YxUserRecharge> wrapper = Wrappers.lambdaQuery();
        wrapper.select(YxUserRecharge::getUid)
                .eq(YxUserRecharge::getPaid,OrderInfoEnum.PAY_STATUS_1.getValue())
                .apply("date_format(create_time, '%Y-%m-%d') = {0}", date);
        return baseMapper.selectCount(wrapper);
    }

    @Override
    public BigDecimal getRechargeOrderAmountByDate(String date) {
        QueryWrapper<YxUserRecharge> wrapper = Wrappers.query();
        wrapper.select("IFNULL(sum(price), 0) as price")
                .eq("paid", OrderInfoEnum.PAY_STATUS_1.getValue())
                .apply("date_format(create_time, '%Y-%m-%d') = {0}", date);
        return baseMapper.selectOne(wrapper).getPrice();
    }

    @Override
    public Integer getRechargeUserNumByDate(String date) {
        QueryWrapper<YxUserRecharge> wrapper = Wrappers.query();
        wrapper.select("id")
                .eq("paid", OrderInfoEnum.PAY_STATUS_1.getValue())
                .apply("date_format(create_time, '%Y-%m-%d') = {0}", date)
                .groupBy("uid");
        List<YxUserRecharge> list = baseMapper.selectList(wrapper);
        if (CollUtil.isNotEmpty(list)) {
            return list.size();
        }
        return 0;
    }

    @Override
    public Integer getTotalPeople() {
        QueryWrapper<YxUserRecharge> wrapper = Wrappers.query();
        wrapper.select("id")
                .eq("paid", OrderInfoEnum.PAY_STATUS_1.getValue())
                .groupBy("uid");
        List<YxUserRecharge> list = baseMapper.selectList(wrapper);
        if (CollUtil.isNotEmpty(list)) {
            return list.size();
        }
        return 0;
    }

    @Override
    public BigDecimal getTotalPrice() {
        QueryWrapper<YxUserRecharge> wrapper = Wrappers.query();
        wrapper.select("IFNULL(sum(price), 0) as price")
                .eq("paid", OrderInfoEnum.PAY_STATUS_1.getValue());
        return baseMapper.selectOne(wrapper).getPrice();
    }
}
