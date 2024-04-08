
-- yshop_cloud_mall 数据库执行 ---------------------
CREATE TABLE `yx_product_day_record` (
 `id` bigint(20) NOT NULL AUTO_INCREMENT,
 `date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '日期',
 `product_id` int DEFAULT NULL COMMENT '商品id',
 `page_view` int DEFAULT NULL COMMENT '浏览量',
 `collect_num` int DEFAULT NULL COMMENT '收藏量',
 `add_cart_num` int DEFAULT NULL COMMENT '加购件数',
 `order_product_num` int DEFAULT NULL COMMENT '下单商品数（销售件数）',
 `order_success_product_fee` decimal(10,2) DEFAULT NULL COMMENT '销售额',
 `tenant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户ID',
 PRIMARY KEY (`id`) USING BTREE,
 KEY `date` (`date`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='商品日记录表';


CREATE TABLE `yx_trading_day_record` (
 `id` bigint(20) NOT NULL AUTO_INCREMENT,
 `date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '日期',
 `product_order_num` int DEFAULT NULL COMMENT '订单数量',
 `product_order_pay_num` int DEFAULT NULL COMMENT '订单支付数量',
 `product_order_pay_fee` decimal(10,2) DEFAULT NULL COMMENT '订单支付金额',
 `product_order_refund_num` int DEFAULT NULL COMMENT '订单退款数量',
 `product_order_refund_fee` decimal(10,2) DEFAULT NULL COMMENT '订单退款金额',
 `recharge_order_num` int DEFAULT NULL COMMENT '充值订单数量',
 `recharge_order_fee` decimal(10,2) DEFAULT NULL COMMENT '充值订单金额',
 `balance_pay_fee` decimal(10,2) DEFAULT NULL COMMENT '余额支付金额',
 `brokerage_fee` decimal(10,2) DEFAULT NULL COMMENT '支付佣金金额（用户确认到账佣金）',
 `tenant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户ID',
 PRIMARY KEY (`id`) USING BTREE,
 KEY `date` (`date`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='商城交易日记录表';


CREATE TABLE `yx_shopping_product_day_record` (
`id` bigint(20) NOT NULL AUTO_INCREMENT,
`date` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '日期',
`add_product_num` int DEFAULT NULL COMMENT '新增商品数量',
`page_view` int DEFAULT NULL COMMENT '浏览量',
`collect_num` int DEFAULT NULL COMMENT '收藏量',
`add_cart_num` int DEFAULT NULL COMMENT '加购件数',
`order_product_num` int DEFAULT NULL COMMENT '下单商品数',
`order_success_product_num` int DEFAULT NULL COMMENT '交易成功商品数',
`tenant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户ID',
PRIMARY KEY (`id`) USING BTREE,
KEY `date` (`date`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='商城商品日记录表';




-- yshop_cloud_upms 数据库执行 ---------------------
INSERT INTO `menu` (`i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, `tenant_id`) VALUES (b'0', '商品统计', 'parentView/index', 272, 1, 'chart', 'Chat', b'1', b'0', '', '2019-10-03 17:40:19', NULL, 1, NULL, 0, '0000');
INSERT INTO `menu` (`i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, `tenant_id`) VALUES (b'0', '商品统计', 'managerShop/shop/dashboard/product/index', 2055, 11, 'shopping', 'statistic', b'0', b'0', 'Statistic', '2019-10-03 17:42:35', 'YXSTORECATEGORY_ALL,YXSTORECATEGORY_SELECT', 1, NULL, 0, '0000');
INSERT INTO `menu` (`i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, `tenant_id`) VALUES (b'0', '用户统计', 'managerShop/shop/dashboard/user/index', 2055, 11, 'user', 'user', b'0', b'0', 'User', '2019-10-03 17:42:35', 'YXSTORECATEGORY_ALL,YXSTORECATEGORY_SELECT', 1, NULL, 0, '0000');
INSERT INTO `menu` (`i_frame`, `name`, `component`, `pid`, `sort`, `icon`, `path`, `cache`, `hidden`, `component_name`, `create_time`, `permission`, `type`, `update_time`, `is_del`, `tenant_id`) VALUES (b'0', '交易统计', 'managerShop/shop/dashboard/transaction/index', 2055, 11, 'price', 'transaction', b'0', b'0', 'Transaction', '2019-10-03 17:42:35', 'YXSTORECATEGORY_ALL,YXSTORECATEGORY_SELECT', 1, NULL, 0, '0000');



-- yshop_cloud_xxljob 数据库执行 ---------------------
INSERT INTO `xxl_job_group` (`app_name`, `title`, `address_type`, `address_list`, `update_time`) VALUES ('mall-job', '商品模块调度任务', 0, NULL, '2023-04-16 16:53:48');
INSERT INTO `xxl_job_info` (`job_group`, `job_desc`, `add_time`, `update_time`, `author`, `alarm_email`, `schedule_type`, `schedule_conf`, `misfire_strategy`, `executor_route_strategy`, `executor_handler`, `executor_param`, `executor_block_strategy`, `executor_timeout`, `executor_fail_retry_count`, `glue_type`, `glue_source`, `glue_remark`, `glue_updatetime`, `child_jobid`, `trigger_status`, `trigger_last_time`, `trigger_next_time`) VALUES ( 1, '更新dashboard数据- 每天凌晨零点零1分点执行', '2021-03-29 09:36:56', '2023-03-29 16:31:46', 'yshop', '', 'CRON', '0 1 0 * * ?', 'DO_NOTHING', 'ROUND', 'co.yixiang.DashboardSchedule.autoStatistics', '', 'SERIAL_EXECUTION', 0, 1, 'BEAN', '', 'GLUE代码初始化', '2021-03-29 09:36:56', '', 0, 0, 0);
