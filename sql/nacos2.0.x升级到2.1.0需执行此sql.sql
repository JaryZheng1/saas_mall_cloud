SET FOREIGN_KEY_CHECKS=0;

ALTER TABLE `yshop_cloud_nacos`.`config_info` ADD COLUMN `encrypted_data_key` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT '秘钥' AFTER `c_schema`;

ALTER TABLE `yshop_cloud_nacos`.`config_info_beta` ADD COLUMN `encrypted_data_key` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT '秘钥' AFTER `tenant_id`;

ALTER TABLE `yshop_cloud_nacos`.`his_config_info` ADD COLUMN `encrypted_data_key` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT '秘钥' AFTER `tenant_id`;

ALTER TABLE `yshop_cloud_nacos`.`his_config_info` MODIFY COLUMN `id` bigint(64) UNSIGNED NOT NULL FIRST;

ALTER TABLE `yshop_cloud_nacos`.`permissions` CHARACTER SET = utf8, COLLATE = utf8_general_ci;

ALTER TABLE `yshop_cloud_nacos`.`permissions` MODIFY COLUMN `role` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL FIRST;

ALTER TABLE `yshop_cloud_nacos`.`permissions` MODIFY COLUMN `resource` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL AFTER `role`;

ALTER TABLE `yshop_cloud_nacos`.`permissions` MODIFY COLUMN `action` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL AFTER `resource`;

ALTER TABLE `yshop_cloud_nacos`.`roles` CHARACTER SET = utf8, COLLATE = utf8_general_ci;

ALTER TABLE `yshop_cloud_nacos`.`roles` MODIFY COLUMN `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL FIRST;

ALTER TABLE `yshop_cloud_nacos`.`roles` MODIFY COLUMN `role` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL AFTER `username`;

ALTER TABLE `yshop_cloud_nacos`.`users` CHARACTER SET = utf8, COLLATE = utf8_general_ci;

ALTER TABLE `yshop_cloud_nacos`.`users` MODIFY COLUMN `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL FIRST;

ALTER TABLE `yshop_cloud_nacos`.`users` MODIFY COLUMN `password` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL AFTER `username`;

SET FOREIGN_KEY_CHECKS=1;
