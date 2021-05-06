/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50732
 Source Host           : localhost:3306
 Source Schema         : yshop_cloud_nacos

 Target Server Type    : MySQL
 Target Server Version : 50732
 File Encoding         : 65001

 Date: 06/05/2021 23:13:48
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
  `src_ip` varchar(50) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
  `app_name` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  `c_desc` varchar(256) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `c_use` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `effect` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `c_schema` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfo_datagrouptenant`(`data_id`, `group_id`, `tenant_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 206 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = 'config_info' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info
-- ----------------------------
INSERT INTO `config_info` VALUES (1, 'application-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  jackson:\n    serialization:\n      write-dates-as-timestamps: true\n  datasource:\n    username: root\n    password: 123456\n  redis:\n    database: 6 \n    host: 127.0.0.1\n    port: 6379\n    password:\n    lettuce:\n      pool:\n        min-idle: 8\n        max-idle: 500\n        max-active: 2000\n        max-wait: 10000\n    timeout: 5000\n#请求处理的超时时间\nribbon:\n  ReadTimeout: 10000\n  ConnectTimeout: 10000\n\n# feign 配置\nfeign:\n  sentinel:\n    enabled: true\n  okhttp:\n    enabled: true\n  httpclient:\n    enabled: false\n  client:\n    config:\n      default:\n        connectTimeout: 10000\n        readTimeout: 10000\n  compression:\n    request:\n      enabled: true\n    response:\n      enabled: true\n\n# 暴露监控端点\nmanagement:\n  endpoints:\n    web:\n      exposure:\n        include: \'*\'\n\n# 认证配置\nsecurity:\n  oauth2:\n    client:\n      client-id: yshop\n      client-secret: 123456\n      scope: server\n    resource:\n      loadBalanced: true\n      token-info-uri: http://yshop-auth/oauth/check_token\n    ignore:\n      urls:\n        - /v2/api-docs\n        - /actuator/**\n        - /user/info/*\n        - /api/auth/**\n        - /weixinOauth/**\n        - /shopindex/**\n        - /operlog\n        - /logininfor\n        - /wechat/notify\n        - /notify/refund\n        - /wechat/serve\n        - /wechat/auth\n        - /wxapp/config\n        - /wechat/config\n        - /logs/save\n        - /file/**\n        - /upload/**\n        - /localStorage/**\n        - /admin/order/detail/*\n        - /order/paySuccess\n        - /article/**\n        - /order/retrunStock\n        - /canvas/**\n        - /products/integral\n# 文件存储路径\nfile:\n  path: /home/yshop/file/\n  avatar: /home/yshop/avatar/\n  # 文件大小 /M\n  maxSize: 100\n  avatarMaxSize: 5\n\nmybatis-plus:\n  check-config-location: true\n  mapperLocations: classpath:mapper/**/*.xml\n  configuration:\n    map-underscore-to-camel-case: true\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  global-config:\n    db-config:\n      id-type: auto\n      logic-delete-value: 1\n      logic-not-delete-value: 0\n\n\n#是否允许生成代码，生产环境设置为false\ngenerator:\n  enabled: true\n\n\n# swagger 配置\nswagger:\n  title: 系统模块接口文档\n  license: Powered By yshop\n  licenseUrl: https://www.yixiang.co\n  authorization:\n    name: Yshop OAuth\n    auth-regex: ^.*$\n    authorization-scope-list:\n      - scope: server\n        description: 客户端授权范围\n    token-url-list:\n      - http://localhost:8081/auth/oauth/token\n\ntask:\n  pool:\n    # 核心线程池大小\n    core-pool-size: 10\n    # 最大线程数\n    max-pool-size: 30\n    # 活跃时间\n    keep-alive-seconds: 60\n    # 队列容量\n    queue-capacity: 50', '03872c84d7f1d05337f120b62eae171a', '2021-03-25 13:15:53', '2021-03-25 15:23:37', NULL, '0:0:0:0:0:0:0:1', '', '', '通用配置', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (2, 'application-prod.yml', 'DEFAULT_GROUP', '# Spring\r\nspring:\r\n  jackson:\r\n    serialization:\r\n      write-dates-as-timestamps: true\r\n  datasource:\r\n    username: root\r\n    password: 123456\r\n  redis:\r\n    database: 6 \r\n    host: 127.0.0.1\r\n    port: 6306\r\n    password:\r\n    lettuce:\r\n      pool:\r\n        min-idle: 8\r\n        max-idle: 500\r\n        max-active: 2000\r\n        max-wait: 10000\r\n    timeout: 5000\r\n#请求处理的超时时间\r\nribbon:\r\n  ReadTimeout: 10000\r\n  ConnectTimeout: 10000\r\n\r\n# feign 配置\r\nfeign:\r\n  sentinel:\r\n    enabled: true\r\n  okhttp:\r\n    enabled: true\r\n  httpclient:\r\n    enabled: false\r\n  client:\r\n    config:\r\n      default:\r\n        connectTimeout: 10000\r\n        readTimeout: 10000\r\n  compression:\r\n    request:\r\n      enabled: true\r\n    response:\r\n      enabled: true\r\n\r\n# 暴露监控端点\r\nmanagement:\r\n  endpoints:\r\n    web:\r\n      exposure:\r\n        include: \'*\'\r\n\r\n# 认证配置\r\nsecurity:\r\n  oauth2:\r\n    client:\r\n      client-id: yshop\r\n      client-secret: 123456\r\n      scope: server\r\n    resource:\r\n      loadBalanced: true\r\n      token-info-uri: http://yshop-auth/oauth/check_token\r\n    ignore:\r\n      urls:\r\n        - /v2/api-docs\r\n        - /actuator/**\r\n        - /user/info/*\r\n        - /api/auth/**\r\n        - /weixinOauth/**\r\n        - /shopindex/**\r\n        - /operlog\r\n        - /logininfor\r\n        - /wechat/notify\r\n        - /notify/refund\r\n        - /wechat/serve\r\n        - /wechat/auth\r\n        - /wxapp/config\r\n        - /wechat/config\r\n        - /logs/save\r\n        - /file/**\r\n        - /upload/**\r\n        - /localStorage/**\r\n        - /admin/order/detail/*\r\n        - /order/paySuccess\r\n        - /article/**\r\n        - /order/retrunStock\r\n        - /canvas/**\r\n        - /products/integral\r\n# 文件存储路径\r\nfile:\r\n  path: /home/yshop/file/\r\n  avatar: /home/yshop/avatar/\r\n  # 文件大小 /M\r\n  maxSize: 100\r\n  avatarMaxSize: 5\r\n\r\nmybatis-plus:\r\n  check-config-location: true\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    map-underscore-to-camel-case: true\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n  global-config:\r\n    db-config:\r\n      id-type: auto\r\n      logic-delete-value: 1\r\n      logic-not-delete-value: 0\r\n\r\n\r\n#是否允许生成代码，生产环境设置为false\r\ngenerator:\r\n  enabled: true\r\n\r\n\r\n# swagger 配置\r\nswagger:\r\n  title: 系统模块接口文档\r\n  license: Powered By yshop\r\n  licenseUrl: https://www.yixiang.co\r\n  authorization:\r\n    name: Yshop OAuth\r\n    auth-regex: ^.*$\r\n    authorization-scope-list:\r\n      - scope: server\r\n        description: 客户端授权范围\r\n    token-url-list:\r\n      - http://localhost:8081/auth/oauth/token\r\n\r\ntask:\r\n  pool:\r\n    # 核心线程池大小\r\n    core-pool-size: 10\r\n    # 最大线程数\r\n    max-pool-size: 30\r\n    # 活跃时间\r\n    keep-alive-seconds: 60\r\n    # 队列容量\r\n    queue-capacity: 50', 'f9c151041ed684b1eef798cb30b4f0cb', '2021-03-25 13:16:32', '2021-03-25 13:16:32', NULL, '0:0:0:0:0:0:0:1', '', '', '通用配置', NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (3, 'yshop-gateway-dev.yml', 'DEFAULT_GROUP', 'spring:\n  cloud:\n    gateway:\n      discovery:\n        locator:\n          lowerCaseServiceId: true\n          enabled: true\n      routes:\n        # 认证中心\n        - id: yshop-auth\n          uri: lb://yshop-auth\n          predicates:\n            - Path=/auth/**\n          filters:\n            # 验证码处理\n            - ValidateCodeFilter\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n        # 系统模块\n        - id: yshop-upms\n          uri: lb://yshop-upms\n          predicates:\n            - Path=/system/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n       # 系统模块\n        - id: yshop-gen\n          uri: lb://yshop-gen\n          predicates:\n            - Path=/gen/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n         # 系统模块\n        - id: yshop-mall\n          uri: lb://yshop-mall\n          predicates:\n            - Path=/mall/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n           # 系统模块\n        - id: yshop-weixin\n          uri: lb://yshop-weixin\n          predicates:\n            - Path=/weixin/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n   \n  \n', '67f1760476191c791e9321a6d45ce3b5', '2021-03-25 13:19:14', '2021-03-25 13:19:14', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (4, 'yshop-auth-dev.yml', 'DEFAULT_GROUP', 'spring: \n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\n#seata配置\nseata:\n  enabled: true\n  application-id: ${spring.application.name}\n  tx-service-group: mall_service_group_dev\n  config:\n    type: nacos\n    nacos:\n      namespace:\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      userName: \"nacos\"\n      password: \"nacos\"\n  registry:\n    type: nacos\n    nacos:\n      application: seata-server\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      namespace:\n      userName: \"nacos\"\n      password: \"nacos\"', 'bca9f30e623a679fce96b3a55d836287', '2021-03-25 13:19:14', '2021-03-25 15:28:17', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (5, 'yshop-monitor-dev.yml', 'DEFAULT_GROUP', 'spring: \n  security:\n    user:\n      name: yshop\n      password: 123456\n  boot:\n    admin:\n      client:\n        url: http://localhost:8088\n      ui:\n        title: yshop服务状态监控\n      notify:\n        dingtalk:\n          enabled: true\n          webhook-token: https://oapi.dingtalk.com/robot/send?access_token=bc1a1982dd41473b56371f1e7fe5acfc72c48b2038712bdcef8755c7705af228', 'c41428ecdb170fad620ebcaf35455afe', '2021-03-25 13:19:14', '2021-03-25 13:19:14', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (6, 'yshop-upms-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\n\n\n#密码加密传输，前端公钥加密，后端私钥解密\nrsa:\n  private_key: MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEA0vfvyTdGJkdbHkB8mp0f3FE0GYP3AYPaJF7jUd1M0XxFSE2ceK3k2kw20YvQ09NJKk+OMjWQl9WitG9pB6tSCQIDAQABAkA2SimBrWC2/wvauBuYqjCFwLvYiRYqZKThUS3MZlebXJiLB+Ue/gUifAAKIg1avttUZsHBHrop4qfJCwAI0+YRAiEA+W3NK/RaXtnRqmoUUkb59zsZUBLpvZgQPfj1MhyHDz0CIQDYhsAhPJ3mgS64NbUZmGWuuNKp5coY2GIj/zYDMJp6vQIgUueLFXv/eZ1ekgz2Oi67MNCk5jeTF2BurZqNLR3MSmUCIFT3Q6uHMtsB9Eha4u7hS31tj1UWE+D+ADzp59MGnoftAiBeHT7gDMuqeJHPL4b+kC+gzV4FGTfhR9q3tTbklZkD2A==\n\n#七牛云\nqiniu:\n  # 文件大小 /M\n  max-size: 15\n\n#邮箱验证码有效时间/分钟\ncode:\n  expiration: 5\n\n#seata配置\nseata:\n  enabled: true\n  application-id: ${spring.application.name}\n  tx-service-group: mall_service_group_dev\n  config:\n    type: nacos\n    nacos:\n      namespace:\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      userName: \"nacos\"\n      password: \"nacos\"\n  registry:\n    type: nacos\n    nacos:\n      application: seata-server\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      namespace:\n      userName: \"nacos\"\n      password: \"nacos\"', '066b5844754093e5942e932ae1d4a17d', '2021-03-25 13:19:14', '2021-03-25 15:28:50', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (7, 'yshop-mall-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.mall.common.domain\n  \nyshop:\n  security:\n    jwt-key: yshopmini\n    token-expired-in: 86400000\n\n#seata配置\nseata:\n  enabled: true\n  application-id: ${spring.application.name}\n  tx-service-group: mall_service_group_dev\n  config:\n    type: nacos\n    nacos:\n      namespace:\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      userName: \"nacos\"\n      password: \"nacos\"\n  registry:\n    type: nacos\n    nacos:\n      application: seata-server\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      namespace:\n      userName: \"nacos\"\n      password: \"nacos\"', '8069a71197e9af050208990242a3ceb9', '2021-03-25 13:19:14', '2021-03-25 15:29:13', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (8, 'yshop-weixin-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.weixin.common.domain\n\n#seata配置\nseata:\n  enabled: true\n  application-id: ${spring.application.name}\n  tx-service-group: mall_service_group_dev\n  config:\n    type: nacos\n    nacos:\n      namespace:\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      userName: \"nacos\"\n      password: \"nacos\"\n  registry:\n    type: nacos\n    nacos:\n      application: seata-server\n      serverAddr: 127.0.0.1:8848\n      group: SEATA_GROUP_DEV\n      namespace:\n      userName: \"nacos\"\n      password: \"nacos\"', 'e20ca200bf259b49ef58b9fae622eb48', '2021-03-25 13:19:14', '2021-03-26 09:21:11', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (9, 'xxl-job-admin-dev.yml', 'DEFAULT_GROUP', '# xxl\r\nxxl:\r\n  job:\r\n    i18n: zh_CN\r\n    logretentiondays: 30\r\n    triggerpool:\r\n      fast.max: 200\r\n      slow.max: 200\r\n\r\n# mybatis\r\nmybatis:\r\n  mapper-locations: classpath:/mybatis-mapper/*Mapper.xml\r\n\r\n# spring\r\nspring:\r\n  datasource:\r\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_xxljob?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    username: root\r\n    password: 123456\r\n  mvc:\r\n    static-path-pattern: /static/**\r\n  freemarker:\r\n    suffix: .ftl\r\n    request-context-attribute: request\r\n    settings:\r\n      number_format: 0.##########\r\n  mail:\r\n    host: smtp.mxhichina.com\r\n    port: 465\r\n    from: xxxx@gitee.wang\r\n    username: xxxx@gitee.wang\r\n    password: xxxx\r\n    properties:\r\n      mail:\r\n        smtp:\r\n          auth: true\r\n          ssl.enable: true\r\n          starttls.enable: false\r\n          required: false\r\n# spring boot admin 配置\r\n\r\nmanagement:\r\n  health:\r\n    mail:\r\n      enabled: false\r\n  endpoints:\r\n    web:\r\n      exposure:\r\n        include: \'*\'\r\n  endpoint:\r\n    health:\r\n      show-details: ALWAYS\r\n', 'b9a420d066db68832c681eddb3a25785', '2021-04-11 16:46:33', '2021-04-11 16:46:33', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (10, 'xxl-job-admin-prod.yml', 'DEFAULT_GROUP', '# xxl\r\nxxl:\r\n  job:\r\n    i18n: zh_CN\r\n    logretentiondays: 30\r\n    triggerpool:\r\n      fast.max: 200\r\n      slow.max: 200\r\n\r\n# mybatis\r\nmybatis:\r\n  mapper-locations: classpath:/mybatis-mapper/*Mapper.xml\r\n\r\n# spring\r\nspring:\r\n  datasource:\r\n    url: jdbc:mysql://127.0.0.1:3306/yshop_cloud_xxljob?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&nullCatalogMeansCurrent=true&allowPublicKeyRetrieval=true\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    username: root\r\n    password: 123456\r\n  mvc:\r\n    static-path-pattern: /static/**\r\n  freemarker:\r\n    suffix: .ftl\r\n    request-context-attribute: request\r\n    settings:\r\n      number_format: 0.##########\r\n  mail:\r\n    host: smtp.mxhichina.com\r\n    port: 465\r\n    from: xxxx@gitee.wang\r\n    username: xxxx@gitee.wang\r\n    password: xxxx\r\n    properties:\r\n      mail:\r\n        smtp:\r\n          auth: true\r\n          ssl.enable: true\r\n          starttls.enable: false\r\n          required: false\r\n# spring boot admin 配置\r\n\r\nmanagement:\r\n  health:\r\n    mail:\r\n      enabled: false\r\n  endpoints:\r\n    web:\r\n      exposure:\r\n        include: \'*\'\r\n  endpoint:\r\n    health:\r\n      show-details: ALWAYS\r\n', 'b9a420d066db68832c681eddb3a25785', '2021-04-11 16:46:33', '2021-04-11 16:46:33', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (11, 'yshop-gateway-prod.yml', 'DEFAULT_GROUP', 'spring:\n  cloud:\n    gateway:\n      discovery:\n        locator:\n          lowerCaseServiceId: true\n          enabled: true\n      routes:\n        # 认证中心\n        - id: yshop-auth\n          uri: lb://yshop-auth\n          predicates:\n            - Path=/auth/**\n          filters:\n            # 验证码处理\n            - ValidateCodeFilter\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n        # 系统模块\n        - id: yshop-upms\n          uri: lb://yshop-upms\n          predicates:\n            - Path=/system/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n       # 系统模块\n        - id: yshop-gen\n          uri: lb://yshop-gen\n          predicates:\n            - Path=/gen/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n         # 系统模块\n        - id: yshop-mall\n          uri: lb://yshop-mall\n          predicates:\n            - Path=/mall/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n           # 系统模块\n        - id: yshop-weixin\n          uri: lb://yshop-weixin\n          predicates:\n            - Path=/weixin/**\n          filters:\n            - name: BlackListUrlFilter\n              args:\n                blacklistUrl:\n                  - /user/info/*\n            - StripPrefix=1\n            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Allow-Methods Access-Control-Allow-Headers Vary\n   \n  \n', '67f1760476191c791e9321a6d45ce3b5', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (12, 'yshop-auth-prod.yml', 'DEFAULT_GROUP', 'spring: \n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3366/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n', '5c3c99d0fca059e211b36bef5ffff18d', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (13, 'yshop-monitor-prod.yml', 'DEFAULT_GROUP', 'spring: \n  security:\n    user:\n      name: yshop\n      password: 123456\n  boot:\n    admin:\n      client:\n        url: http://localhost:8088\n      ui:\n        title: yshop服务状态监控\n      notify:\n        dingtalk:\n          enabled: true\n          webhook-token: https://oapi.dingtalk.com/robot/send?access_token=bc1a1982dd41473b56371f1e7fe5acfc72c48b2038712bdcef8755c7705af228', 'c41428ecdb170fad620ebcaf35455afe', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (14, 'yshop-upms-prod.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3366/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain\n\n\n#密码加密传输，前端公钥加密，后端私钥解密\nrsa:\n  private_key: MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEA0vfvyTdGJkdbHkB8mp0f3FE0GYP3AYPaJF7jUd1M0XxFSE2ceK3k2kw20YvQ09NJKk+OMjWQl9WitG9pB6tSCQIDAQABAkA2SimBrWC2/wvauBuYqjCFwLvYiRYqZKThUS3MZlebXJiLB+Ue/gUifAAKIg1avttUZsHBHrop4qfJCwAI0+YRAiEA+W3NK/RaXtnRqmoUUkb59zsZUBLpvZgQPfj1MhyHDz0CIQDYhsAhPJ3mgS64NbUZmGWuuNKp5coY2GIj/zYDMJp6vQIgUueLFXv/eZ1ekgz2Oi67MNCk5jeTF2BurZqNLR3MSmUCIFT3Q6uHMtsB9Eha4u7hS31tj1UWE+D+ADzp59MGnoftAiBeHT7gDMuqeJHPL4b+kC+gzV4FGTfhR9q3tTbklZkD2A==\n\n#七牛云\nqiniu:\n  # 文件大小 /M\n  max-size: 15\n\n#邮箱验证码有效时间/分钟\ncode:\n  expiration: 5', '4bb06747baad03cc79b3bb3e60b31768', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (15, 'yshop-mall-prod.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3366/yshop_cloud_mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.mall.common.domain\n  \nyshop:\n  security:\n    jwt-key: yshopmini\n    token-expired-in: 86400000', 'fa04a0e46ae1ec855a1bb5b6ab8ce2df', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (16, 'yshop-weixin-prod.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://127.0.0.1:3366/yshop_cloud_weixin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.weixin.common.domain\n', 'b0dbaaef7f5df49644ed2064b44d8c8c', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (17, 'sentinel-yshop-gateway-prod', 'DEFAULT_GROUP', '[\n    {\n        \"resource\": \"yshop-auth\",\n        \"count\": 500,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-upms\",\n        \"count\": 1000,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-gen\",\n        \"count\": 200,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-job\",\n        \"count\": 300,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    }\n]', 'f482645f19e7c4be5dabce1861a93e6f', '2021-03-25 13:20:47', '2021-03-25 13:23:01', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'json', '');
INSERT INTO `config_info` VALUES (18, 'yshop-gen-prod.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://localhost:3366/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain', 'ff03eb68b849980d1aa4e7ad46755328', '2021-03-25 13:20:47', '2021-03-25 13:20:47', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'yaml', NULL);
INSERT INTO `config_info` VALUES (21, 'sentinel-yshop-gateway-dev', 'DEFAULT_GROUP', '[\n    {\n        \"resource\": \"yshop-auth\",\n        \"count\": 500,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-upms\",\n        \"count\": 1000,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-gen\",\n        \"count\": 200,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    },\n	{\n        \"resource\": \"yshop-job\",\n        \"count\": 300,\n        \"grade\": 1,\n        \"limitApp\": \"default\",\n        \"strategy\": 0,\n        \"controlBehavior\": 0\n    }\n]', 'f482645f19e7c4be5dabce1861a93e6f', '2021-03-25 13:23:47', '2021-03-25 13:23:47', NULL, '0:0:0:0:0:0:0:1', '', '', '', NULL, NULL, 'json', NULL);
INSERT INTO `config_info` VALUES (22, 'yshop-gen-dev.yml', 'DEFAULT_GROUP', '# Spring\nspring:\n  datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://localhost:3306/yshop_cloud_upms?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8\n\nmybatis-plus:\n  typeAliasesPackage: co.yixiang.upms.common.system,co.yixiang.upms.common.gen.domain,co.yixiang.upms.common.job.domain', 'c4bf89ed9ed68f07cd81050b95f1fddf', '2021-03-25 13:23:47', '2021-03-25 15:29:46', NULL, '0:0:0:0:0:0:0:1', '', '', '', '', '', 'yaml', '');
INSERT INTO `config_info` VALUES (30, 'transport.type', 'SEATA_GROUP_DEV', 'TCP', 'b136ef5f6a01d816991fe3cf7a6ac763', '2021-03-25 15:16:41', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (31, 'transport.server', 'SEATA_GROUP_DEV', 'NIO', 'b6d9dfc0fb54277321cebc0fff55df2f', '2021-03-25 15:16:42', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (32, 'transport.heartbeat', 'SEATA_GROUP_DEV', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-03-25 15:16:42', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (33, 'transport.enableClientBatchSendRequest', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:43', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (34, 'transport.threadFactory.bossThreadPrefix', 'SEATA_GROUP_DEV', 'NettyBoss', '0f8db59a3b7f2823f38a70c308361836', '2021-03-25 15:16:43', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (35, 'transport.threadFactory.workerThreadPrefix', 'SEATA_GROUP_DEV', 'NettyServerNIOWorker', 'a78ec7ef5d1631754c4e72ae8a3e9205', '2021-03-25 15:16:44', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (36, 'transport.threadFactory.serverExecutorThreadPrefix', 'SEATA_GROUP_DEV', 'NettyServerBizHandler', '11a36309f3d9df84fa8b59cf071fa2da', '2021-03-25 15:16:44', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (37, 'transport.threadFactory.shareBossWorker', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:44', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (38, 'transport.threadFactory.clientSelectorThreadPrefix', 'SEATA_GROUP_DEV', 'NettyClientSelector', 'cd7ec5a06541e75f5a7913752322c3af', '2021-03-25 15:16:45', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (39, 'transport.threadFactory.clientSelectorThreadSize', 'SEATA_GROUP_DEV', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-03-25 15:16:45', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (40, 'transport.threadFactory.clientWorkerThreadPrefix', 'SEATA_GROUP_DEV', 'NettyClientWorkerThread', '61cf4e69a56354cf72f46dc86414a57e', '2021-03-25 15:16:46', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (41, 'transport.threadFactory.bossThreadSize', 'SEATA_GROUP_DEV', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-03-25 15:16:46', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (42, 'transport.threadFactory.workerThreadSize', 'SEATA_GROUP_DEV', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-03-25 15:16:46', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (43, 'transport.shutdown.wait', 'SEATA_GROUP_DEV', '3', 'eccbc87e4b5ce2fe28308fd9f2a7baf3', '2021-03-25 15:16:47', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (44, 'service.vgroupMapping.auth_service_group_dev', 'SEATA_GROUP_DEV', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-03-25 15:16:47', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (45, 'service.vgroupMapping.upms_service_group_dev', 'SEATA_GROUP_DEV', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-03-25 15:16:48', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (46, 'service.vgroupMapping.mall_service_group_dev', 'SEATA_GROUP_DEV', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-03-25 15:16:48', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (47, 'service.vgroupMapping.weixin_service_group_dev', 'SEATA_GROUP_DEV', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-03-25 15:16:48', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (48, 'service.default.grouplist', 'SEATA_GROUP_DEV', '127.0.0.1:8091', 'c32ce0d3e264525dcdada751f98143a3', '2021-03-25 15:16:49', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (49, 'service.enableDegrade', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:49', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (50, 'service.disableGlobalTransaction', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:50', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (51, 'client.rm.asyncCommitBufferLimit', 'SEATA_GROUP_DEV', '10000', 'b7a782741f667201b54880c925faec4b', '2021-03-25 15:16:50', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (52, 'client.rm.lock.retryInterval', 'SEATA_GROUP_DEV', '10', 'd3d9446802a44259755d38e6d163e820', '2021-03-25 15:16:50', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (53, 'client.rm.lock.retryTimes', 'SEATA_GROUP_DEV', '30', '34173cb38f07f89ddbebc2ac9128303f', '2021-03-25 15:16:51', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (54, 'client.rm.lock.retryPolicyBranchRollbackOnConflict', 'SEATA_GROUP_DEV', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-03-25 15:16:51', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (55, 'client.rm.reportRetryCount', 'SEATA_GROUP_DEV', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-03-25 15:16:51', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (56, 'client.rm.tableMetaCheckEnable', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:52', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (57, 'client.rm.tableMetaCheckerInterval', 'SEATA_GROUP_DEV', '60000', '2b4226dd7ed6eb2d419b881f3ae9c97c', '2021-03-25 15:16:52', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (58, 'client.rm.sqlParserType', 'SEATA_GROUP_DEV', 'druid', '3d650fb8a5df01600281d48c47c9fa60', '2021-03-25 15:16:52', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (59, 'client.rm.reportSuccessEnable', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:53', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (60, 'client.rm.sagaBranchRegisterEnable', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:53', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (61, 'client.tm.commitRetryCount', 'SEATA_GROUP_DEV', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-03-25 15:16:54', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (62, 'client.tm.rollbackRetryCount', 'SEATA_GROUP_DEV', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-03-25 15:16:54', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (63, 'client.tm.defaultGlobalTransactionTimeout', 'SEATA_GROUP_DEV', '60000', '2b4226dd7ed6eb2d419b881f3ae9c97c', '2021-03-25 15:16:54', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (64, 'client.tm.degradeCheck', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:16:55', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (65, 'client.tm.degradeCheckAllowTimes', 'SEATA_GROUP_DEV', '10', 'd3d9446802a44259755d38e6d163e820', '2021-03-25 15:16:55', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (66, 'client.tm.degradeCheckPeriod', 'SEATA_GROUP_DEV', '2000', '08f90c1a417155361a5c4b8d297e0d78', '2021-03-25 15:16:55', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (67, 'store.mode', 'SEATA_GROUP_DEV', 'db', 'd77d5e503ad1439f585ac494268b351b', '2021-03-25 15:16:56', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (68, 'store.file.dir', 'SEATA_GROUP_DEV', 'file_store/data', '6a8dec07c44c33a8a9247cba5710bbb2', '2021-03-25 15:16:56', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (69, 'store.file.maxBranchSessionSize', 'SEATA_GROUP_DEV', '16384', 'c76fe1d8e08462434d800487585be217', '2021-03-25 15:16:57', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (70, 'store.file.maxGlobalSessionSize', 'SEATA_GROUP_DEV', '512', '10a7cdd970fe135cf4f7bb55c0e3b59f', '2021-03-25 15:16:57', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (71, 'store.file.fileWriteBufferCacheSize', 'SEATA_GROUP_DEV', '16384', 'c76fe1d8e08462434d800487585be217', '2021-03-25 15:16:57', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (72, 'store.file.flushDiskMode', 'SEATA_GROUP_DEV', 'async', '0df93e34273b367bb63bad28c94c78d5', '2021-03-25 15:16:58', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (73, 'store.file.sessionReloadReadSize', 'SEATA_GROUP_DEV', '100', 'f899139df5e1059396431415e770c6dd', '2021-03-25 15:16:58', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (74, 'store.db.datasource', 'SEATA_GROUP_DEV', 'druid', '3d650fb8a5df01600281d48c47c9fa60', '2021-03-25 15:16:58', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (75, 'store.db.dbType', 'SEATA_GROUP_DEV', 'mysql', '81c3b080dad537de7e10e0987a4bf52e', '2021-03-25 15:16:59', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (76, 'store.db.driverClassName', 'SEATA_GROUP_DEV', 'com.mysql.jdbc.Driver', '683cf0c3a5a56cec94dfac94ca16d760', '2021-03-25 15:16:59', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (77, 'store.db.url', 'SEATA_GROUP_DEV', 'jdbc:mysql://localhost:3306/yshop_cloud_seata?useUnicode=true&rewriteBatchedStatements=true', '08d0ce18828e17a5dd02998ddae6ff96', '2021-03-25 15:16:59', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (78, 'store.db.user', 'SEATA_GROUP_DEV', 'root', '63a9f0ea7bb98050796b649e85481845', '2021-03-25 15:17:00', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (79, 'store.db.password', 'SEATA_GROUP_DEV', '123456', 'e10adc3949ba59abbe56e057f20f883e', '2021-03-25 15:17:00', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (80, 'store.db.minConn', 'SEATA_GROUP_DEV', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-03-25 15:17:01', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (81, 'store.db.maxConn', 'SEATA_GROUP_DEV', '30', '34173cb38f07f89ddbebc2ac9128303f', '2021-03-25 15:17:01', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (82, 'store.db.globalTable', 'SEATA_GROUP_DEV', 'global_table', '8b28fb6bb4c4f984df2709381f8eba2b', '2021-03-25 15:17:01', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (83, 'store.db.branchTable', 'SEATA_GROUP_DEV', 'branch_table', '54bcdac38cf62e103fe115bcf46a660c', '2021-03-25 15:17:02', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (84, 'store.db.queryLimit', 'SEATA_GROUP_DEV', '100', 'f899139df5e1059396431415e770c6dd', '2021-03-25 15:17:02', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (85, 'store.db.lockTable', 'SEATA_GROUP_DEV', 'lock_table', '55e0cae3b6dc6696b768db90098b8f2f', '2021-03-25 15:17:02', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (86, 'store.db.maxWait', 'SEATA_GROUP_DEV', '5000', 'a35fe7f7fe8217b4369a0af4244d1fca', '2021-03-25 15:17:03', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (87, 'store.redis.mode', 'SEATA_GROUP_DEV', 'single', 'dd5c07036f2975ff4bce568b6511d3bc', '2021-03-25 15:17:03', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (88, 'store.redis.single.host', 'SEATA_GROUP_DEV', '127.0.0.1', 'f528764d624db129b32c21fbca0cb8d6', '2021-03-25 15:17:04', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (89, 'store.redis.single.port', 'SEATA_GROUP_DEV', '6379', '92c3b916311a5517d9290576e3ea37ad', '2021-03-25 15:17:04', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (90, 'store.redis.maxConn', 'SEATA_GROUP_DEV', '10', 'd3d9446802a44259755d38e6d163e820', '2021-03-25 15:17:04', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (91, 'store.redis.minConn', 'SEATA_GROUP_DEV', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-03-25 15:17:05', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (92, 'store.redis.maxTotal', 'SEATA_GROUP_DEV', '100', 'f899139df5e1059396431415e770c6dd', '2021-03-25 15:17:05', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (93, 'store.redis.database', 'SEATA_GROUP_DEV', '0', 'cfcd208495d565ef66e7dff9f98764da', '2021-03-25 15:17:05', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (94, 'store.redis.queryLimit', 'SEATA_GROUP_DEV', '100', 'f899139df5e1059396431415e770c6dd', '2021-03-25 15:17:06', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (95, 'server.recovery.committingRetryPeriod', 'SEATA_GROUP_DEV', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-03-25 15:17:07', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (96, 'server.recovery.asynCommittingRetryPeriod', 'SEATA_GROUP_DEV', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-03-25 15:17:07', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (97, 'server.recovery.rollbackingRetryPeriod', 'SEATA_GROUP_DEV', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-03-25 15:17:07', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (98, 'server.recovery.timeoutRetryPeriod', 'SEATA_GROUP_DEV', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-03-25 15:17:08', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (99, 'server.maxCommitRetryTimeout', 'SEATA_GROUP_DEV', '-1', '6bb61e3b7bce0931da574d19d1d82c88', '2021-03-25 15:17:08', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (100, 'server.maxRollbackRetryTimeout', 'SEATA_GROUP_DEV', '-1', '6bb61e3b7bce0931da574d19d1d82c88', '2021-03-25 15:17:08', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (101, 'server.rollbackRetryTimeoutUnlockEnable', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:17:09', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (102, 'client.undo.dataValidation', 'SEATA_GROUP_DEV', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-03-25 15:17:09', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (103, 'client.undo.logSerialization', 'SEATA_GROUP_DEV', 'jackson', 'b41779690b83f182acc67d6388c7bac9', '2021-03-25 15:17:09', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (104, 'client.undo.onlyCareUpdateColumns', 'SEATA_GROUP_DEV', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-03-25 15:17:10', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (105, 'server.undo.logSaveDays', 'SEATA_GROUP_DEV', '7', '8f14e45fceea167a5a36dedd4bea2543', '2021-03-25 15:17:10', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (106, 'server.undo.logDeletePeriod', 'SEATA_GROUP_DEV', '86400000', 'f4c122804fe9076cb2710f55c3c6e346', '2021-03-25 15:17:10', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (107, 'client.undo.logTable', 'SEATA_GROUP_DEV', 'undo_log', '2842d229c24afe9e61437135e8306614', '2021-03-25 15:17:11', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (108, 'client.undo.compress.enable', 'SEATA_GROUP_DEV', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-03-25 15:17:11', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (109, 'client.undo.compress.type', 'SEATA_GROUP_DEV', 'zip', 'adcdbd79a8d84175c229b192aadc02f2', '2021-03-25 15:17:12', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (110, 'client.undo.compress.threshold', 'SEATA_GROUP_DEV', '64k', 'bd44a6458bdbff0b5cac721ba361f035', '2021-03-25 15:17:12', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (111, 'log.exceptionRate', 'SEATA_GROUP_DEV', '100', 'f899139df5e1059396431415e770c6dd', '2021-03-25 15:17:12', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (112, 'transport.serialization', 'SEATA_GROUP_DEV', 'seata', 'b943081c423b9a5416a706524ee05d40', '2021-03-25 15:17:13', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (113, 'transport.compressor', 'SEATA_GROUP_DEV', 'none', '334c4a4c42fdb79d7ebc3e73b517e6f8', '2021-03-25 15:17:13', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (114, 'metrics.enabled', 'SEATA_GROUP_DEV', 'false', '68934a3e9455fa72420237eb05902327', '2021-03-25 15:17:13', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (115, 'metrics.registryType', 'SEATA_GROUP_DEV', 'compact', '7cf74ca49c304df8150205fc915cd465', '2021-03-25 15:17:14', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (116, 'metrics.exporterList', 'SEATA_GROUP_DEV', 'prometheus', 'e4f00638b8a10e6994e67af2f832d51c', '2021-03-25 15:17:14', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);
INSERT INTO `config_info` VALUES (117, 'metrics.exporterPrometheusPort', 'SEATA_GROUP_DEV', '9898', '7b9dc501afe4ee11c56a4831e20cee71', '2021-03-25 15:17:15', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', '', '', NULL, NULL, NULL, 'text', NULL);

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
  `src_ip` varchar(50) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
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
  `src_ip` varchar(50) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT 'source ip',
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
  `src_ip` varchar(50) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `op_type` char(10) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT '' COMMENT '租户字段',
  PRIMARY KEY (`nid`) USING BTREE,
  INDEX `idx_gmt_create`(`gmt_create`) USING BTREE,
  INDEX `idx_gmt_modified`(`gmt_modified`) USING BTREE,
  INDEX `idx_did`(`data_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 214 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '多租户改造' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of his_config_info
-- ----------------------------
INSERT INTO `his_config_info` VALUES (30, 126, 'transport.type', 'SEATA_GROUP_DEV', '', 'TCP', 'b136ef5f6a01d816991fe3cf7a6ac763', '2021-05-06 23:00:15', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (31, 127, 'transport.server', 'SEATA_GROUP_DEV', '', 'NIO', 'b6d9dfc0fb54277321cebc0fff55df2f', '2021-05-06 23:00:15', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (32, 128, 'transport.heartbeat', 'SEATA_GROUP_DEV', '', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-05-06 23:00:15', '2021-05-06 15:00:15', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (33, 129, 'transport.enableClientBatchSendRequest', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:15', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (34, 130, 'transport.threadFactory.bossThreadPrefix', 'SEATA_GROUP_DEV', '', 'NettyBoss', '0f8db59a3b7f2823f38a70c308361836', '2021-05-06 23:00:15', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (35, 131, 'transport.threadFactory.workerThreadPrefix', 'SEATA_GROUP_DEV', '', 'NettyServerNIOWorker', 'a78ec7ef5d1631754c4e72ae8a3e9205', '2021-05-06 23:00:15', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (36, 132, 'transport.threadFactory.serverExecutorThreadPrefix', 'SEATA_GROUP_DEV', '', 'NettyServerBizHandler', '11a36309f3d9df84fa8b59cf071fa2da', '2021-05-06 23:00:15', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (37, 133, 'transport.threadFactory.shareBossWorker', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:16', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (38, 134, 'transport.threadFactory.clientSelectorThreadPrefix', 'SEATA_GROUP_DEV', '', 'NettyClientSelector', 'cd7ec5a06541e75f5a7913752322c3af', '2021-05-06 23:00:16', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (39, 135, 'transport.threadFactory.clientSelectorThreadSize', 'SEATA_GROUP_DEV', '', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-05-06 23:00:16', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (40, 136, 'transport.threadFactory.clientWorkerThreadPrefix', 'SEATA_GROUP_DEV', '', 'NettyClientWorkerThread', '61cf4e69a56354cf72f46dc86414a57e', '2021-05-06 23:00:16', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (41, 137, 'transport.threadFactory.bossThreadSize', 'SEATA_GROUP_DEV', '', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-05-06 23:00:16', '2021-05-06 15:00:16', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (42, 138, 'transport.threadFactory.workerThreadSize', 'SEATA_GROUP_DEV', '', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-05-06 23:00:16', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (43, 139, 'transport.shutdown.wait', 'SEATA_GROUP_DEV', '', '3', 'eccbc87e4b5ce2fe28308fd9f2a7baf3', '2021-05-06 23:00:16', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (44, 140, 'service.vgroupMapping.auth_service_group_dev', 'SEATA_GROUP_DEV', '', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-05-06 23:00:16', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (45, 141, 'service.vgroupMapping.upms_service_group_dev', 'SEATA_GROUP_DEV', '', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-05-06 23:00:16', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (46, 142, 'service.vgroupMapping.mall_service_group_dev', 'SEATA_GROUP_DEV', '', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-05-06 23:00:17', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (47, 143, 'service.vgroupMapping.weixin_service_group_dev', 'SEATA_GROUP_DEV', '', 'default', 'c21f969b5f03d33d43e04f8f136e7682', '2021-05-06 23:00:17', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (48, 144, 'service.default.grouplist', 'SEATA_GROUP_DEV', '', '127.0.0.1:8091', 'c32ce0d3e264525dcdada751f98143a3', '2021-05-06 23:00:17', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (49, 145, 'service.enableDegrade', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:17', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (50, 146, 'service.disableGlobalTransaction', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:17', '2021-05-06 15:00:17', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (51, 147, 'client.rm.asyncCommitBufferLimit', 'SEATA_GROUP_DEV', '', '10000', 'b7a782741f667201b54880c925faec4b', '2021-05-06 23:00:17', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (52, 148, 'client.rm.lock.retryInterval', 'SEATA_GROUP_DEV', '', '10', 'd3d9446802a44259755d38e6d163e820', '2021-05-06 23:00:17', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (53, 149, 'client.rm.lock.retryTimes', 'SEATA_GROUP_DEV', '', '30', '34173cb38f07f89ddbebc2ac9128303f', '2021-05-06 23:00:17', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (54, 150, 'client.rm.lock.retryPolicyBranchRollbackOnConflict', 'SEATA_GROUP_DEV', '', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-05-06 23:00:17', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (55, 151, 'client.rm.reportRetryCount', 'SEATA_GROUP_DEV', '', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-05-06 23:00:18', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (56, 152, 'client.rm.tableMetaCheckEnable', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:18', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (57, 153, 'client.rm.tableMetaCheckerInterval', 'SEATA_GROUP_DEV', '', '60000', '2b4226dd7ed6eb2d419b881f3ae9c97c', '2021-05-06 23:00:18', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (58, 154, 'client.rm.sqlParserType', 'SEATA_GROUP_DEV', '', 'druid', '3d650fb8a5df01600281d48c47c9fa60', '2021-05-06 23:00:18', '2021-05-06 15:00:18', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (59, 155, 'client.rm.reportSuccessEnable', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:18', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (60, 156, 'client.rm.sagaBranchRegisterEnable', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:18', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (61, 157, 'client.tm.commitRetryCount', 'SEATA_GROUP_DEV', '', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-05-06 23:00:18', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (62, 158, 'client.tm.rollbackRetryCount', 'SEATA_GROUP_DEV', '', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-05-06 23:00:18', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (63, 159, 'client.tm.defaultGlobalTransactionTimeout', 'SEATA_GROUP_DEV', '', '60000', '2b4226dd7ed6eb2d419b881f3ae9c97c', '2021-05-06 23:00:19', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (64, 160, 'client.tm.degradeCheck', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:19', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (65, 161, 'client.tm.degradeCheckAllowTimes', 'SEATA_GROUP_DEV', '', '10', 'd3d9446802a44259755d38e6d163e820', '2021-05-06 23:00:19', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (66, 162, 'client.tm.degradeCheckPeriod', 'SEATA_GROUP_DEV', '', '2000', '08f90c1a417155361a5c4b8d297e0d78', '2021-05-06 23:00:19', '2021-05-06 15:00:19', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (67, 163, 'store.mode', 'SEATA_GROUP_DEV', '', 'db', 'd77d5e503ad1439f585ac494268b351b', '2021-05-06 23:00:19', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (68, 164, 'store.file.dir', 'SEATA_GROUP_DEV', '', 'file_store/data', '6a8dec07c44c33a8a9247cba5710bbb2', '2021-05-06 23:00:19', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (69, 165, 'store.file.maxBranchSessionSize', 'SEATA_GROUP_DEV', '', '16384', 'c76fe1d8e08462434d800487585be217', '2021-05-06 23:00:19', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (70, 166, 'store.file.maxGlobalSessionSize', 'SEATA_GROUP_DEV', '', '512', '10a7cdd970fe135cf4f7bb55c0e3b59f', '2021-05-06 23:00:19', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (71, 167, 'store.file.fileWriteBufferCacheSize', 'SEATA_GROUP_DEV', '', '16384', 'c76fe1d8e08462434d800487585be217', '2021-05-06 23:00:19', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (72, 168, 'store.file.flushDiskMode', 'SEATA_GROUP_DEV', '', 'async', '0df93e34273b367bb63bad28c94c78d5', '2021-05-06 23:00:20', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (73, 169, 'store.file.sessionReloadReadSize', 'SEATA_GROUP_DEV', '', '100', 'f899139df5e1059396431415e770c6dd', '2021-05-06 23:00:20', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (74, 170, 'store.db.datasource', 'SEATA_GROUP_DEV', '', 'druid', '3d650fb8a5df01600281d48c47c9fa60', '2021-05-06 23:00:20', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (75, 171, 'store.db.dbType', 'SEATA_GROUP_DEV', '', 'mysql', '81c3b080dad537de7e10e0987a4bf52e', '2021-05-06 23:00:20', '2021-05-06 15:00:20', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (76, 172, 'store.db.driverClassName', 'SEATA_GROUP_DEV', '', 'com.mysql.jdbc.Driver', '683cf0c3a5a56cec94dfac94ca16d760', '2021-05-06 23:00:20', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (77, 173, 'store.db.url', 'SEATA_GROUP_DEV', '', 'jdbc:mysql://localhost:3306/yshop_cloud_seata?useUnicode=true&rewriteBatchedStatements=true', '08d0ce18828e17a5dd02998ddae6ff96', '2021-05-06 23:00:20', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (78, 174, 'store.db.user', 'SEATA_GROUP_DEV', '', 'root', '63a9f0ea7bb98050796b649e85481845', '2021-05-06 23:00:20', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (79, 175, 'store.db.password', 'SEATA_GROUP_DEV', '', '123456', 'e10adc3949ba59abbe56e057f20f883e', '2021-05-06 23:00:20', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (80, 176, 'store.db.minConn', 'SEATA_GROUP_DEV', '', '5', 'e4da3b7fbbce2345d7772b0674a318d5', '2021-05-06 23:00:20', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (81, 177, 'store.db.maxConn', 'SEATA_GROUP_DEV', '', '30', '34173cb38f07f89ddbebc2ac9128303f', '2021-05-06 23:00:21', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (82, 178, 'store.db.globalTable', 'SEATA_GROUP_DEV', '', 'global_table', '8b28fb6bb4c4f984df2709381f8eba2b', '2021-05-06 23:00:21', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (83, 179, 'store.db.branchTable', 'SEATA_GROUP_DEV', '', 'branch_table', '54bcdac38cf62e103fe115bcf46a660c', '2021-05-06 23:00:21', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (84, 180, 'store.db.queryLimit', 'SEATA_GROUP_DEV', '', '100', 'f899139df5e1059396431415e770c6dd', '2021-05-06 23:00:21', '2021-05-06 15:00:21', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (85, 181, 'store.db.lockTable', 'SEATA_GROUP_DEV', '', 'lock_table', '55e0cae3b6dc6696b768db90098b8f2f', '2021-05-06 23:00:21', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (86, 182, 'store.db.maxWait', 'SEATA_GROUP_DEV', '', '5000', 'a35fe7f7fe8217b4369a0af4244d1fca', '2021-05-06 23:00:21', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (87, 183, 'store.redis.mode', 'SEATA_GROUP_DEV', '', 'single', 'dd5c07036f2975ff4bce568b6511d3bc', '2021-05-06 23:00:21', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (88, 184, 'store.redis.single.host', 'SEATA_GROUP_DEV', '', '127.0.0.1', 'f528764d624db129b32c21fbca0cb8d6', '2021-05-06 23:00:21', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (89, 185, 'store.redis.single.port', 'SEATA_GROUP_DEV', '', '6379', '92c3b916311a5517d9290576e3ea37ad', '2021-05-06 23:00:21', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (90, 186, 'store.redis.maxConn', 'SEATA_GROUP_DEV', '', '10', 'd3d9446802a44259755d38e6d163e820', '2021-05-06 23:00:22', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (91, 187, 'store.redis.minConn', 'SEATA_GROUP_DEV', '', '1', 'c4ca4238a0b923820dcc509a6f75849b', '2021-05-06 23:00:22', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (92, 188, 'store.redis.maxTotal', 'SEATA_GROUP_DEV', '', '100', 'f899139df5e1059396431415e770c6dd', '2021-05-06 23:00:22', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (93, 189, 'store.redis.database', 'SEATA_GROUP_DEV', '', '0', 'cfcd208495d565ef66e7dff9f98764da', '2021-05-06 23:00:22', '2021-05-06 15:00:22', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (94, 190, 'store.redis.queryLimit', 'SEATA_GROUP_DEV', '', '100', 'f899139df5e1059396431415e770c6dd', '2021-05-06 23:00:22', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (95, 191, 'server.recovery.committingRetryPeriod', 'SEATA_GROUP_DEV', '', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-05-06 23:00:22', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (96, 192, 'server.recovery.asynCommittingRetryPeriod', 'SEATA_GROUP_DEV', '', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-05-06 23:00:22', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (97, 193, 'server.recovery.rollbackingRetryPeriod', 'SEATA_GROUP_DEV', '', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-05-06 23:00:23', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (98, 194, 'server.recovery.timeoutRetryPeriod', 'SEATA_GROUP_DEV', '', '1000', 'a9b7ba70783b617e9998dc4dd82eb3c5', '2021-05-06 23:00:23', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (99, 195, 'server.maxCommitRetryTimeout', 'SEATA_GROUP_DEV', '', '-1', '6bb61e3b7bce0931da574d19d1d82c88', '2021-05-06 23:00:23', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (100, 196, 'server.maxRollbackRetryTimeout', 'SEATA_GROUP_DEV', '', '-1', '6bb61e3b7bce0931da574d19d1d82c88', '2021-05-06 23:00:23', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (101, 197, 'server.rollbackRetryTimeoutUnlockEnable', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:23', '2021-05-06 15:00:23', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (102, 198, 'client.undo.dataValidation', 'SEATA_GROUP_DEV', '', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-05-06 23:00:23', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (103, 199, 'client.undo.logSerialization', 'SEATA_GROUP_DEV', '', 'jackson', 'b41779690b83f182acc67d6388c7bac9', '2021-05-06 23:00:23', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (104, 200, 'client.undo.onlyCareUpdateColumns', 'SEATA_GROUP_DEV', '', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-05-06 23:00:23', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (105, 201, 'server.undo.logSaveDays', 'SEATA_GROUP_DEV', '', '7', '8f14e45fceea167a5a36dedd4bea2543', '2021-05-06 23:00:23', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (106, 202, 'server.undo.logDeletePeriod', 'SEATA_GROUP_DEV', '', '86400000', 'f4c122804fe9076cb2710f55c3c6e346', '2021-05-06 23:00:24', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (107, 203, 'client.undo.logTable', 'SEATA_GROUP_DEV', '', 'undo_log', '2842d229c24afe9e61437135e8306614', '2021-05-06 23:00:24', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (108, 204, 'client.undo.compress.enable', 'SEATA_GROUP_DEV', '', 'true', 'b326b5062b2f0e69046810717534cb09', '2021-05-06 23:00:24', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (109, 205, 'client.undo.compress.type', 'SEATA_GROUP_DEV', '', 'zip', 'adcdbd79a8d84175c229b192aadc02f2', '2021-05-06 23:00:24', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (110, 206, 'client.undo.compress.threshold', 'SEATA_GROUP_DEV', '', '64k', 'bd44a6458bdbff0b5cac721ba361f035', '2021-05-06 23:00:24', '2021-05-06 15:00:24', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (111, 207, 'log.exceptionRate', 'SEATA_GROUP_DEV', '', '100', 'f899139df5e1059396431415e770c6dd', '2021-05-06 23:00:24', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (112, 208, 'transport.serialization', 'SEATA_GROUP_DEV', '', 'seata', 'b943081c423b9a5416a706524ee05d40', '2021-05-06 23:00:24', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (113, 209, 'transport.compressor', 'SEATA_GROUP_DEV', '', 'none', '334c4a4c42fdb79d7ebc3e73b517e6f8', '2021-05-06 23:00:24', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (114, 210, 'metrics.enabled', 'SEATA_GROUP_DEV', '', 'false', '68934a3e9455fa72420237eb05902327', '2021-05-06 23:00:24', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (115, 211, 'metrics.registryType', 'SEATA_GROUP_DEV', '', 'compact', '7cf74ca49c304df8150205fc915cd465', '2021-05-06 23:00:25', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (116, 212, 'metrics.exporterList', 'SEATA_GROUP_DEV', '', 'prometheus', 'e4f00638b8a10e6994e67af2f832d51c', '2021-05-06 23:00:25', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');
INSERT INTO `his_config_info` VALUES (117, 213, 'metrics.exporterPrometheusPort', 'SEATA_GROUP_DEV', '', '9898', '7b9dc501afe4ee11c56a4831e20cee71', '2021-05-06 23:00:25', '2021-05-06 15:00:25', NULL, '0:0:0:0:0:0:0:1', 'U', '');

-- ----------------------------
-- Table structure for permissions
-- ----------------------------
DROP TABLE IF EXISTS `permissions`;
CREATE TABLE `permissions`  (
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `resource` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `action` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  UNIQUE INDEX `uk_role_permission`(`role`, `resource`, `action`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of permissions
-- ----------------------------

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles`  (
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  UNIQUE INDEX `idx_user_role`(`username`, `role`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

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
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `enabled` tinyint(1) NOT NULL,
  PRIMARY KEY (`username`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('nacos', '$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu', 1);

SET FOREIGN_KEY_CHECKS = 1;
