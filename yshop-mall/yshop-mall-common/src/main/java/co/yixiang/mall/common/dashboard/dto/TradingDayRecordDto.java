/**
* Copyright (C) 2018-2022
* All rights reserved, Designed By www.yixiang.co
* 注意：
* 本软件为www.yixiang.co开发研制，未经购买不得使用
* 购买后可获得全部源代码（禁止转卖、分享、上传到码云、github等开源平台）
* 一经发现盗用、分享等行为，将追究法律责任，后果自负
*/
package co.yixiang.mall.common.dashboard.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.io.Serializable;

/**
* @author yshop
* @date 2022-12-11
*/
@Data
public class TradingDayRecordDto implements Serializable {

    private Long id;

    /** 日期 */
    private String date;

    /** 订单数量 */
    private Integer productOrderNum;

    /** 订单支付数量 */
    private Integer productOrderPayNum;

    /** 订单支付金额 */
    private BigDecimal productOrderPayFee;

    /** 订单退款数量 */
    private Integer productOrderRefundNum;

    /** 订单退款金额 */
    private BigDecimal productOrderRefundFee;

    /** 充值订单数量 */
    private Integer rechargeOrderNum;

    /** 充值订单金额 */
    private BigDecimal rechargeOrderFee;

    /** 余额支付金额 */
    private BigDecimal balancePayFee;

    /** 支付佣金金额（用户确认到账佣金） */
    private BigDecimal brokerageFee;

    /** 租户ID */
    private String tenantId;
}
