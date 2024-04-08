package co.yixiang.mall.common.sales.param;

import lombok.Data;

/**
 * 销售dto
 *
 * @author yshop
 * @date 2022/01/02
 */
@Data
public class SalesCheckDto {

    /**
     * 售后id
     */
    private Long salesId;

    /**
     * 订单编号
     */
    private String orderCode;

    /**
     * 审核状态0成功1失败
     */
    private Integer approvalStatus;

    /**
     * 收货人
     */
    private String consignee;

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 地址
     */
    private String address;
}
