/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 50729
 Source Host           : localhost:3306
 Source Schema         : yshop_cloud_nacos

 Target Server Type    : MySQL
 Target Server Version : 50729
 File Encoding         : 65001

 Date: 10/11/2020 22:59:04
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for config_info
-- ----------------------------
DROP TABLE IF EXISTS `config_info`;
CREATE TABLE `config_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `content` longtext CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'content',
  `md5` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT 'source user',
  `src_ip` varchar(20) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  `c_desc` varchar(256) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `c_use` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `effect` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `c_schema` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfo_datagrouptenant`(`data_id`, `group_id`, `tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 81 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'config_info' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info
-- ----------------------------
INSERT INTO `config_info` VALUES (1, 'application-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    database: 6\n    host: localhost\n    port: 6379\n    password:\n    lettuce:\n      pool:\n        min-idle: 8\n        max-idle: 500\n        max-active: 2000\n        max-wait: 10000\n    timeout: 5000\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /shopindex/**\n        - /operlog\n        - /logininfor\n        - /wechat/notify\n        - /notify/refund\n        - /wechat/serve\n        - /wxapp/config\n        - /wechat/config\n        - /logs/save\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8081/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '48b1a072bdb6ae3228bcb4bf84426a1d', '2019-11-29 16:31:20', '2020-11-10 22:39:09', NULL, '127.0.0.1', '', '', '通用配置', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (2, 'yshop-gateway-dev.yml', 'DEFAULT_GROUP', 'spring:\r\n  cloud:\r\n    gateway:\r\n      discovery:\r\n        locator:\r\n          lowerCaseServiceId: true\r\n          enabled: true\r\n      routes:\r\n        # 认证中心\r\n        - id: yshop-auth\r\n          uri: lb://yshop-auth\r\n          predicates:\r\n            - Path=/auth/**\r\n          filters:\r\n            # 验证码处理\r\n            - ValidateCodeFilter\r\n            - StripPrefix=1\r\n        # 系统模块\r\n        - id: yshop-upms\r\n          uri: lb://yshop-upms\r\n          predicates:\r\n            - Path=/system/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n       # 系统模块\r\n        - id: yshop-gen\r\n          uri: lb://yshop-gen\r\n          predicates:\r\n            - Path=/gen/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n         # 系统模块\r\n        - id: yshop-mall\r\n          uri: lb://yshop-mall\r\n          predicates:\r\n            - Path=/mall/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n           # 系统模块\r\n        - id: yshop-weixin\r\n          uri: lb://yshop-weixin\r\n          predicates:\r\n            - Path=/weixin/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n   \r\n  \r\n', '64ba106d9108514b7d91d1b87a6d7bed', '2020-05-14 14:17:55', '2020-11-09 14:14:35', NULL, '127.0.0.1', '', '', '网关模块', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (3, 'yshop-auth-dev.yml', 'DEFAULT_GROUP', 'spring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n', 'af57ba4db05c12e70af52f918b85bc04', '2020-05-14 13:20:49', '2020-11-09 19:22:43', NULL, '127.0.0.1', '', '', '认证中心', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (4, 'yshop-monitor-dev.yml', 'DEFAULT_GROUP', '# Spring\r\nspring: \r\n  security:\r\n    user:\r\n      name: yshop\r\n      password: 123456\r\n  boot:\r\n    admin:\r\n      ui:\r\n        title: yshop服务状态监控\r\n', 'ebfe4112392f4274b03d46c7e3d38b83', '2020-05-19 15:14:01', '2020-08-20 21:35:10', NULL, '192.168.0.101', '', '', '监控中心', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (5, 'yshop-upms-dev.yml', 'DEFAULT_GROUP', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\r\n\r\n\r\n\r\n#七牛云\r\nqiniu:\r\n  # 文件大小 /M\r\n  max-size: 15\r\n\r\n#邮箱验证码有效时间/分钟\r\ncode:\r\n  expiration: 5', '25cb3cb8178568ae41b478581eeec9d4', '2020-05-14 13:37:04', '2020-11-09 19:23:51', NULL, '127.0.0.1', '', '', '系统模块', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (6, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.mall.common.domain\r\n  \r\nyshop:\r\n  security:\r\n    jwt-key: yshopmini\r\n    token-expired-in: 86400000', 'a0e9d65fa65111f50e4d0222b6cf949e', '2020-05-14 13:54:50', '2020-11-10 20:55:37', NULL, '127.0.0.1', '', '', '商城', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (7, 'yshop-weixin-dev.yml', 'DEFAULT_GROUP', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.weixin.common.domain', 'fd70274483cff72e9ad6edce14bd2851', '2020-05-14 13:58:46', '2020-11-09 19:23:33', NULL, '127.0.0.1', '', '', '微信模块', 'null', 'null', 'yaml', 'null');
INSERT INTO `config_info` VALUES (8, 'sentinel-yshop-gateway', 'DEFAULT_GROUP', '[\r\n    {\r\n        \"resource\": \"yshop-auth\",\r\n        \"count\": 500,\r\n        \"grade\": 1,\r\n        \"limitApp\": \"default\",\r\n        \"strategy\": 0,\r\n        \"controlBehavior\": 0\r\n    },\r\n	{\r\n        \"resource\": \"yshop-upms\",\r\n        \"count\": 1000,\r\n        \"grade\": 1,\r\n        \"limitApp\": \"default\",\r\n        \"strategy\": 0,\r\n        \"controlBehavior\": 0\r\n    },\r\n	{\r\n        \"resource\": \"yshop-gen\",\r\n        \"count\": 200,\r\n        \"grade\": 1,\r\n        \"limitApp\": \"default\",\r\n        \"strategy\": 0,\r\n        \"controlBehavior\": 0\r\n    },\r\n	{\r\n        \"resource\": \"yshop-job\",\r\n        \"count\": 300,\r\n        \"grade\": 1,\r\n        \"limitApp\": \"default\",\r\n        \"strategy\": 0,\r\n        \"controlBehavior\": 0\r\n    }\r\n]', '8bd3e99ffea90c73b46b0082b6cac9d9', '2020-06-09 12:14:01', '2020-08-23 16:55:02', NULL, '0:0:0:0:0:0:0:1', '', '', 'null', 'null', 'null', 'json', 'null');
INSERT INTO `config_info` VALUES (56, 'yshop-gen.yml', 'DEFAULT_GROUP', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain', '6af226d106eded4a6ea13278bc1c2efa', '2020-09-10 16:56:52', '2020-11-09 19:21:55', NULL, '127.0.0.1', '', '', '代码生成器', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (58, 'yshop-tx-manage-dev.yml', 'DEFAULT_GROUP', 'spring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_txmanager?useUnicode=true&characterEncoding=UTF-8&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2b8\r\n  \r\n\r\ntx-lcn:\r\n  manager:\r\n    # TM监听Socket端口.\r\n    port: 8888\r\n    # TM控制台密码\r\n    admin-key: 123456\r\n  logger:\r\n    # 开启日志记录\r\n    enabled: true\r\n    driver-class-name: ${spring.datasource.driver-class-name}\r\n    jdbc-url: ${spring.datasource.url}\r\n    username: ${spring.datasource.username}\r\n    password: ${spring.datasource.password}', '2c2d9947772b70d61bfe21052d46672a', '2020-10-22 15:41:41', '2020-11-09 19:30:04', NULL, '127.0.0.1', '', '', '', '', '', 'yaml', '');

-- ----------------------------
-- Table structure for config_info_aggr
-- ----------------------------
DROP TABLE IF EXISTS `config_info_aggr`;
CREATE TABLE `config_info_aggr`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'group_id',
  `datum_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'datum_id',
  `content` longtext CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT '内容',
  `gmt_modified` datetime(0) NOT NULL COMMENT '修改时间',
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfoaggr_datagrouptenantdatum`(`data_id`, `group_id`, `tenant_id`, `datum_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '增加租户字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_aggr
-- ----------------------------

-- ----------------------------
-- Table structure for config_info_beta
-- ----------------------------
DROP TABLE IF EXISTS `config_info_beta`;
CREATE TABLE `config_info_beta`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'group_id',
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'content',
  `beta_ips` varchar(1024) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'betaIps',
  `md5` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT 'source user',
  `src_ip` varchar(20) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfobeta_datagrouptenant`(`data_id`, `group_id`, `tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'config_info_beta' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_beta
-- ----------------------------

-- ----------------------------
-- Table structure for config_info_tag
-- ----------------------------
DROP TABLE IF EXISTS `config_info_tag`;
CREATE TABLE `config_info_tag`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'group_id',
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `tag_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'tag_id',
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'content',
  `md5` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8 COLLATE utf8_bin NULL COMMENT 'source user',
  `src_ip` varchar(20) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfotag_datagrouptenanttag`(`data_id`, `group_id`, `tenant_id`, `tag_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'config_info_tag' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_tag
-- ----------------------------

-- ----------------------------
-- Table structure for config_tags_relation
-- ----------------------------
DROP TABLE IF EXISTS `config_tags_relation`;
CREATE TABLE `config_tags_relation`  (
  `id` bigint(20) NOT NULL COMMENT 'id',
  `tag_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'tag_name',
  `tag_type` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'tag_type',
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'group_id',
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `nid` bigint(20) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`nid`) USING BTREE,
  UNIQUE INDEX `uk_configtagrelation_configidtag`(`id`, `tag_name`, `tag_type`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'config_tag_relation' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_tags_relation
-- ----------------------------

-- ----------------------------
-- Table structure for group_capacity
-- ----------------------------
DROP TABLE IF EXISTS `group_capacity`;
CREATE TABLE `group_capacity`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL DEFAULT '' COMMENT 'Group ID，空字符表示整个集群',
  `quota` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '配额，0表示使用默认值',
  `usage` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '使用量',
  `max_size` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
  `max_aggr_count` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '聚合子配置最大个数，，0表示使用默认值',
  `max_aggr_size` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
  `max_history_count` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大变更历史数量',
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_group_id`(`group_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '集群、各Group容量信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of group_capacity
-- ----------------------------

-- ----------------------------
-- Table structure for his_config_info
-- ----------------------------
DROP TABLE IF EXISTS `his_config_info`;
CREATE TABLE `his_config_info`  (
  `id` bigint(64) UNSIGNED NOT NULL,
  `nid` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `data_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  `group_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  `md5` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `src_user` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  `src_ip` varchar(20) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `op_type` char(10) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  PRIMARY KEY (`nid`) USING BTREE,
  INDEX `idx_gmt_create`(`gmt_create`) USING BTREE,
  INDEX `idx_gmt_modified`(`gmt_modified`) USING BTREE,
  INDEX `idx_did`(`data_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '多租户改造' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of his_config_info
-- ----------------------------
INSERT INTO `his_config_info` VALUES (3, 1, 'yshop-auth-dev.yml', 'DEFAULT_GROUP', '', 'spring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: 123456\r\n  redis:\r\n    host: localhost\r\n    port: 6379\r\n    password: \r\n', 'cd5dccaa37a3a295d01be09044994e4c', '2020-11-04 12:18:30', '2020-11-04 12:18:31', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 2, 'application-dev.yml', 'DEFAULT_GROUP', '', '#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /operlog\n        - /logininfor\n', '81e43015c23f341d77212808d3b701e4', '2020-11-08 23:27:18', '2020-11-08 23:27:18', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (6, 3, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.mall.common.domain\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8080/auth/oauth/token\r\n\r\n', 'bd5be2b04253b053a9cee70f1884c66a', '2020-11-08 23:43:59', '2020-11-08 23:43:59', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (7, 4, 'yshop-weixin-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.weixin.common.domain\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8080/auth/oauth/token\r\n', '80b3a7b633183d4a73e7fe1e3a9475ad', '2020-11-08 23:44:11', '2020-11-08 23:44:12', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 5, 'application-dev.yml', 'DEFAULT_GROUP', '', '#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\nfile:\n  path: D://upload/\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /operlog\n        - /logininfor\n', '3be008daa2b534da3201b598bb64419b', '2020-11-09 14:13:34', '2020-11-09 14:13:35', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (3, 6, 'yshop-auth-dev.yml', 'DEFAULT_GROUP', '', 'spring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: 123456\r\n  redis:\r\n    host: localhost\r\n    port: 6379\r\n    password: \r\n', 'cd5dccaa37a3a295d01be09044994e4c', '2020-11-09 14:14:06', '2020-11-09 14:14:07', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (2, 7, 'yshop-gateway-dev.yml', 'DEFAULT_GROUP', '', 'spring:\r\n  redis:\r\n    host: localhost\r\n    port: 6379\r\n    password: \r\n  cloud:\r\n    gateway:\r\n      discovery:\r\n        locator:\r\n          lowerCaseServiceId: true\r\n          enabled: true\r\n      routes:\r\n        # 认证中心\r\n        - id: yshop-auth\r\n          uri: lb://yshop-auth\r\n          predicates:\r\n            - Path=/auth/**\r\n          filters:\r\n            # 验证码处理\r\n            - ValidateCodeFilter\r\n            - StripPrefix=1\r\n        # 系统模块\r\n        - id: yshop-upms\r\n          uri: lb://yshop-upms\r\n          predicates:\r\n            - Path=/system/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n       # 系统模块\r\n        - id: yshop-gen\r\n          uri: lb://yshop-gen\r\n          predicates:\r\n            - Path=/gen/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n         # 系统模块\r\n        - id: yshop-mall\r\n          uri: lb://yshop-mall\r\n          predicates:\r\n            - Path=/mall/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n           # 系统模块\r\n        - id: yshop-weixin\r\n          uri: lb://yshop-weixin\r\n          predicates:\r\n            - Path=/weixin/**\r\n          filters:\r\n            - name: BlackListUrlFilter\r\n              args:\r\n                blacklistUrl:\r\n                  - /user/info/*\r\n            - StripPrefix=1\r\n   \r\n  \r\n', 'b7ada3cbbbd631ec21205753a312db9d', '2020-11-09 14:14:34', '2020-11-09 14:14:35', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (56, 8, 'yshop-gen.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring: \r\n  redis:\r\n    host: localhost\r\n    port: 6379\r\n    password: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n#是否允许生成代码，生产环境设置为false\r\ngenerator:\r\n  enabled: true\r\n\r\n\r\n\r\n\r\n', '96aa3695864af0bd5c965ca638d265d6', '2020-11-09 14:15:03', '2020-11-09 14:15:03', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (5, 9, 'yshop-upms-dev.yml', 'DEFAULT_GROUP', '', 'spring: \r\n  redis:\r\n    host: localhost\r\n    port: 6379\r\n    password: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: 123456\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8080/auth/oauth/token\r\n\r\n# 文件存储路径\r\nfile:\r\n  path: D:\\yshop\\file\\\r\n  avatar: D:\\yshop\\avatar\\\r\n  # 文件大小 /M\r\n  maxSize: 100\r\n  avatarMaxSize: 5\r\n\r\n\r\ntask:\r\n  pool:\r\n    # 核心线程池大小\r\n    core-pool-size: 10\r\n    # 最大线程数\r\n    max-pool-size: 30\r\n    # 活跃时间\r\n    keep-alive-seconds: 60\r\n    # 队列容量\r\n    queue-capacity: 50\r\n\r\n#七牛云\r\nqiniu:\r\n  # 文件大小 /M\r\n  max-size: 15\r\n\r\n#邮箱验证码有效时间/分钟\r\ncode:\r\n  expiration: 5', 'ae95fbaff26759e1240985fa9e9e5c74', '2020-11-09 14:15:40', '2020-11-09 14:15:41', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (7, 10, 'yshop-weixin-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: 123456\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.weixin.common.domain\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8080/auth/oauth/token\r\n', '9554ddaf9b10f043b3bbcf0ca5e8d9bb', '2020-11-09 14:16:06', '2020-11-09 14:16:06', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (6, 11, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: 123456\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  typeAliasesPackage: co.yixiang.mall.common.domain\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8080/auth/oauth/token\r\n\r\n', '25e772814adacf6dda15d6ee5a2c3e31', '2020-11-09 14:16:39', '2020-11-09 14:16:39', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 12, 'application-dev.yml', 'DEFAULT_GROUP', '', '#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n# Spring\nspring:\n  redis:\n    host: localhost\n    port: 6379\n    password:\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '883b55aef8cd4bcafa893c1dacb48a3f', '2020-11-09 18:16:52', '2020-11-09 18:16:53', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (56, 13, 'yshop-gen.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain', 'fb9b8c9157acd4702e99b73704405c1d', '2020-11-09 19:21:54', '2020-11-09 19:21:55', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 14, 'application-dev.yml', 'DEFAULT_GROUP', '', '#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n# Spring\nspring:\n  redis:\n    host: localhost\n    port: 6379\n    password:\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', 'd62806cdda7c09950dd8b3f6d436b984', '2020-11-09 19:22:33', '2020-11-09 19:22:33', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (3, 15, 'yshop-auth-dev.yml', 'DEFAULT_GROUP', '', 'spring: \r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n', '1b0a9d17d48f0a65d4681944e230fb95', '2020-11-09 19:22:42', '2020-11-09 19:22:43', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 16, 'application-dev.yml', 'DEFAULT_GROUP', '', '#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n# Spring\nspring:\n  datasource:\n    \n  redis:\n    host: localhost\n    port: 6379\n    password:\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', 'b98c2d187557d425f802e47e402a2dfc', '2020-11-09 19:23:17', '2020-11-09 19:23:17', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (7, 17, 'yshop-weixin-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.weixin.common.domain', 'c3b2aaed72ee07d81e608625dc4ba942', '2020-11-09 19:23:32', '2020-11-09 19:23:33', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (6, 18, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.mall.common.domain', 'b2793566c72519b67aaa7905b099283c', '2020-11-09 19:23:40', '2020-11-09 19:23:41', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (5, 19, 'yshop-upms-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: root\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\r\n\r\n\r\n\r\n#七牛云\r\nqiniu:\r\n  # 文件大小 /M\r\n  max-size: 15\r\n\r\n#邮箱验证码有效时间/分钟\r\ncode:\r\n  expiration: 5', '6a9ebfbdfa251628ca1bc99038ddd4dd', '2020-11-09 19:23:50', '2020-11-09 19:23:51', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (58, 20, 'yshop-tx-manage-dev.yml', 'DEFAULT_GROUP', '', 'spring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_txmanager?useUnicode=true&characterEncoding=UTF-8&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2b8\r\n    username: root\r\n    password: root\r\n  redis:\r\n    database: 0\r\n    host: localhost\r\n    port: 6379\r\n    lettuce:\r\n      pool:\r\n        min-idle: 8\r\n        max-idle: 500\r\n        max-active: 2000\r\n        max-wait: 10000\r\n    timeout: 5000\r\n\r\ntx-lcn:\r\n  manager:\r\n    # TM监听Socket端口.\r\n    port: 8888\r\n    # TM控制台密码\r\n    admin-key: 123456\r\n  logger:\r\n    # 开启日志记录\r\n    enabled: true\r\n    driver-class-name: ${spring.datasource.driver-class-name}\r\n    jdbc-url: ${spring.datasource.url}\r\n    username: ${spring.datasource.username}\r\n    password: ${spring.datasource.password}', '45582014d3e71efdb000447e7f1a6ce5', '2020-11-09 19:30:03', '2020-11-09 19:30:04', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 21, 'application-dev.yml', 'DEFAULT_GROUP', '', '# Spring\nspring:\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    host: localhost\n    port: 6379\n    password:\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '2d450812f6b8e9eb02f7f7f4895ee369', '2020-11-09 19:30:37', '2020-11-09 19:30:37', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 22, 'application-dev.yml', 'DEFAULT_GROUP', '', '# Spring\nspring:\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    database: 6\n    host: localhost\n    port: 6379\n    password:\n    lettuce:\n      pool:\n        min-idle: 8\n        max-idle: 500\n        max-active: 2000\n        max-wait: 10000\n    timeout: 5000\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '7e37119997a9f8fca5d826b8cf90811a', '2020-11-09 20:17:50', '2020-11-09 20:17:50', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 23, 'application-dev.yml', 'DEFAULT_GROUP', '', '# Spring\nspring:\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    database: 6\n    host: localhost\n    port: 6379\n    password:\n    lettuce:\n      pool:\n        min-idle: 8\n        max-idle: 500\n        max-active: 2000\n        max-wait: 10000\n    timeout: 5000\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /shopindex/**\n        - /operlog\n        - /logininfor\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '618001555b35e21f833cb21b6157ece5', '2020-11-10 09:50:42', '2020-11-10 09:50:42', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (6, 24, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '', '# Spring\r\nspring:\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\r\n\r\nmybatis-plus:\r\n  typeAliasesPackage: co.yixiang.mall.common.domain', 'b8e7419325ae94e4b29d4e40508ac2ca', '2020-11-10 20:55:37', '2020-11-10 20:55:37', NULL, '127.0.0.1', 'U', '');
INSERT INTO `his_config_info` VALUES (1, 25, 'application-dev.yml', 'DEFAULT_GROUP', '', '# Spring\nspring:\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    database: 6\n    host: localhost\n    port: 6379\n    password:\n    lettuce:\n      pool:\n        min-idle: 8\n        max-idle: 500\n        max-active: 2000\n        max-wait: 10000\n    timeout: 5000\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /shopindex/**\n        - /operlog\n        - /logininfor\n        - /wechat/notify\n        - /notify/refund\n        - /wechat/serve\n        - /wxapp/config\n        - /wechat/config\n        - /logs/save\n# 文件存储路径\nfile:\n  path: D:\\yshop\\file\\\n  avatar: D:\\yshop\\avatar\\\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8080/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', 'b3a799c2c69d4ce48476d473825f8576', '2020-11-10 22:39:08', '2020-11-10 22:39:09', NULL, '127.0.0.1', 'U', '');

-- ----------------------------
-- Table structure for permissions
-- ----------------------------
DROP TABLE IF EXISTS `permissions`;
CREATE TABLE `permissions`  (
  `role` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `resource` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `action` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  UNIQUE INDEX `uk_role_permission`(`role`, `resource`, `action`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of permissions
-- ----------------------------

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles`  (
  `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `role` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  UNIQUE INDEX `idx_user_role`(`username`, `role`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of roles
-- ----------------------------
INSERT INTO `roles` VALUES ('nacos', 'ROLE_ADMIN');

-- ----------------------------
-- Table structure for tenant_capacity
-- ----------------------------
DROP TABLE IF EXISTS `tenant_capacity`;
CREATE TABLE `tenant_capacity`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL DEFAULT '' COMMENT 'Tenant ID',
  `quota` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '配额，0表示使用默认值',
  `usage` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '使用量',
  `max_size` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
  `max_aggr_count` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '聚合子配置最大个数',
  `max_aggr_size` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
  `max_history_count` int(10) UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大变更历史数量',
  `gmt_create` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `gmt_modified` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '租户容量信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of tenant_capacity
-- ----------------------------

-- ----------------------------
-- Table structure for tenant_info
-- ----------------------------
DROP TABLE IF EXISTS `tenant_info`;
CREATE TABLE `tenant_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `kp` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL COMMENT 'kp',
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `tenant_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT 'tenant_name',
  `tenant_desc` varchar(256) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'tenant_desc',
  `create_source` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'create_source',
  `gmt_create` bigint(20) NOT NULL COMMENT '创建时间',
  `gmt_modified` bigint(20) NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tenant_info_kptenantid`(`kp`, `tenant_id`) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'tenant_info' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of tenant_info
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `password` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `enabled` tinyint(1) NOT NULL,
  PRIMARY KEY (`username`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('nacos', '$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu', 1);

SET FOREIGN_KEY_CHECKS = 1;
