## 微服务版本
## 系统说明

- 基于 Spring Cloud Alibaba 、Spring Boot 2.4.8、xxl-job、Spring-cloud-stream、SpringSecurity OAuth2 SaaS多租户 的 RBAC **商城系统**
- 基于数据驱动视图的理念封装 element-ui，即使没有 vue 的使用经验也能快速上手
- 提供 lambda 、stream api 、webflux 的生产实践

### 核心依赖

| 依赖                   | 版本          |
| ---------------------- | ----------- |
| Spring Boot            | 2.4.8       |
| Spring Cloud           | 2020.0.3    |
| Spring Cloud Alibaba   | 2021.1      |
| Spring Security OAuth2 | 2.4.8       |
| Spring-cloud sentinel  | 2021.1      |
| xxl-job                | 2.3.0       |
| nacos                  | 2.0.3       |
| Spring-cloud-stream    | 3.1.2       |
| Mybatis Plus           | 3.4.2       |
| Vue                    | 全家桶       |
| Element                |             |
| uniapp                 |             |
| hutool                 | 5.3.5       |
| wxjava                 | 4.0.7.B     |
### 模块说明

```lua
yshopcloud-qd  -- 商城后台管理界面

yshop
├── server -- 服务
     ├── nacos-server -- SpringCloud Nacos服务[8848]
     ├── seata-server -- seata seata[8091]
     ├── sentinel-sashbord -- sentinel服务[8080]
├── yshop-auth -- 授权服务提供[9200]
└── yshop-common -- 系统公共模块
     ├── yshop-common-core -- 公共工具类核心包
     ├── yshop-common-feign -- sentinel自动配置
     ├── yshop-common-log -- 日志服务
     ├── yshop-common-mproot -- mybatisPlus 扩展封装
     ├── yshop-common-oss -- oss分布式云存储封装
     ├── yshop-common-redis -- redis 扩展封装
     ├── yshop-common-security -- 安全工具类
     ├── yshop-common-swagger -- 接口文档
     ├── yshop-common-tenant -- SaaS多租户模块封装
     ├── yshop-common-xxljob -- 分布式任务封装
├── yshop-gateway -- Spring Cloud Gateway网关[8081]
├── yshop-gengerator -- 代码生成器[8010]
└── yshop-mall -- 商城业务模块
     └── yshop-upms-biz -- 商城业务处理模块[9202]
     └── yshop-upms-common -- 通用商城业务公共common模块
└── yshop-upms -- 通用用户权限管理模块
     └── yshop-upms-biz -- 通用用户权限管理系统业务处理模块[9201]
     └── yshop-upms-common -- 通用用户权限管理系统公共common模块
└── yshop-visual -- 图形化管理模块
     └── yshop-monitor -- 监控中心[8088]
     └── yshop-xxl-job-admin -- 分布式任务调度平台[9080]
└── yshop-weixin  --商城微信模块
     └── yshop-weixin-biz -- 微信业务处理模块[8001]
     └── yshop-weixin-common -- 微信公共common模块
```

## 文档视频

## 系统架构图

![png](doc/springcloud微服务系统架构图.jpg )

## 快速开始
本项目基于springCloud打造的分布式快速开发框架. 需要了解SpringCloud,SpringBoot,SpringSecurity,分布式原理。

1. 准备环境
    + Java1.8  (v1.8.0_131+)
    + Nacos服务注册和配置中心(v2.0.3) <a href="https://nacos.io/zh-cn/">阿里巴巴nacos.io</a>
    + Redis (v3.2.0+)
    + sentinel-dashboard
    + seata（v1.4.1）
    + rabbitMq（v3.8.0+）
    + Mysql (v5.7+)
    + Maven (v3+)
    + Nodejs (v10+)
   
2. 根据版本执行创建数据库并执行sql脚本,顺序如下(sql文件里面的命名代表版本对应的sql文件)
    + sql/1yshop_cloud_schema.sql
    + sql/yshop_cloud_mall.sql
    + sql/yshop_cloud_upms.sql
    + sql/yshop_cloud_weixin.sql
    + sql/yshop_cloud_nacos.sql
    + sql/yshop_cloud_xxljob.sql
    + sql/yshop_cloud_seata.sql
      ...
    
3.  启动nacos服务发现&配置中心
    + 因为nacosjar包在target目录下被git忽略自行到官网下载nacos。
    放到yshop-clould\server\nacos-server\target\nacos-server.jar下面
    + 访问 http://localhost:8848/nacos/index.html 
    + 默认账号密码都是：nacos
     如图:
     ![nacos](doc/nacos.png "nacos.png")
    
4.  启动seata分布式事务
    + /yshop-clould/server/seata-server/bin
    + 使用sh seata-server.sh启动
     如图:
     ![nacos](doc/seata.png "seata.png")
     
5.  启动Sentinel: 分布式系统的流量防卫兵
    + 访问 http://localhost:8718/#/login 
    + 默认账号密码都是：sentinel
    如图:
    ![sentinel](doc/sentinel.png "sentinel.png")

    
5. 本地启动(按顺序启动)
    1. [必需]YshopGatewayApplication(网关服务)
    2. [必需]XxlJobAdminApplication(分布式任务调度平台)
    3. [必需]YshopAuthApplication(Oathu2鉴权服务)
    4. [必需]YshopUpmsApplication(后台权限管理服务)
    5. [必需]YshopMallApplication(商城业务模块)
    6. [必需]YshopWeixinApplication(微信业务模块)
    7. [非必需]YshopGenApplication(代码生成模块)
    8. [非必需]YshopMonitorApplication(springbootAdmin监控模块)
     
     [nacos控制台](监控服务器)
     ```
        访问 http://localhost:8848/nacos
     ```
   
     [sentinel-dashboard](监控服务器)
      ```
          访问 http://localhost:8718
      ```
     [Springboot-Admin](监控服务器)
      ```
          访问 http://localhost:8088
      ```
     [前端启动 后台管理页面](监控服务器)
    ```bush
        npm install 
        npm run dev
        访问 http://localhost:8013
    ``` 
6. SaaS(多租户开启)
   如图:
   ![sentinel](doc/SaaS.png "SaaS.png")


### 本地开发 运行

yshop 提供了详细的部署文档 包括开发环境安装、服务端代码运行、前端代码运行等。

请务必**完全按照**文档部署运行章节 进行操作，减少踩坑弯路！！




