## 微服务版本
## 系统说明

- 基于 Spring Cloud Hoxton 、Spring Boot 2.3.4.RELEASE、SpringSecurity OAuth2 的 RBAC **商城系统**
- 基于数据驱动视图的理念封装 element-ui，即使没有 vue 的使用经验也能快速上手
- 提供 lambda 、stream api 、webflux 的生产实践

### 核心依赖

| 依赖                   | 版本          |
| ---------------------- | ------------- |
| Spring Boot            | 2.3.4.RELEASE |
| Spring Cloud           | Hoxton.SR8    |
| Spring Cloud Alibaba   | 2.2.3.RELEASE |
| Spring Security OAuth2 | 2.3.6.RELEASE |
| spring-cloud sentinel  | 2.2.3.RELEASE |
| TX-LCN                 | 5.0.2.RELEASE |
| Mybatis Plus           | 3.3.1         |
| Vue                    | 全家桶         |
| Element                |               |
| uniapp                 |               |
| hutool                 |  5.3.5        |
| wxjava                 | 3.9.0         |
### 模块说明

```lua
yshopcloud-qd  -- 商城后台管理界面

yshop
├── server -- 服务
     ├── nacos-server -- SpringCloud Nacos服务[8848]
     ├── sentinel-sashbord -- sentinel服务[8080]
├── yshop-auth -- 授权服务提供[9200]
└── yshop-common -- 系统公共模块
     ├── yshop-common-core -- 公共工具类核心包
     ├── yshop-common-log -- 日志服务
     ├── yshop-common-mproot -- mybatisPlus 扩展封装
     ├── yshop-common-redis -- redis 扩展封装
     ├── yshop-common-security -- 安全工具类
     ├── yshop-common-swagger -- 接口文档
├── yshop-gateway -- Spring Cloud Gateway网关[8081]
├── yshop-gengerator -- 代码生成器[8010]
└── yshop-mall -- 商城业务模块
     └── yshop-upms-biz -- 商城业务处理模块[9202]
     └── yshop-upms-common -- 通用商城业务公共common模块
└── yshop-tx-manage -- tx-lcn分布式事务管理模块[8501]
└── yshop-upms -- 通用用户权限管理模块
     └── yshop-upms-biz -- 通用用户权限管理系统业务处理模块[9201]
     └── yshop-upms-common -- 通用用户权限管理系统公共common模块
└── yshop-visual -- 图形化管理模块
     └── yshop-monitor -- 监控中心[8088]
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
    + Nacos服务注册和配置中心(v1.3.0+) <a href="https://nacos.io/zh-cn/">阿里巴巴nacos.io</a>
    + Redis (v3.2.00+)
    + sentinel-dashboard
    + Mysql (v5.7+)
    + Maven (v3+)
    + Nodejs (v10+)
   
2. 执行创建数据库并执行sql脚本
    + sql/1yshop_schema.sql
    + sql/2yshop_cloud_mall.sql
    + sql/3yshop_cloud_upms.sql
    + sql/4yshop_cloud_txmanager.sql
    + sql/5yshop_cloud_weixin.sql
    + sql/6yshop_cloud_nacos.sql
      ...
    
3.  启动nacos服务发现&配置中心
    + 因为nacosjar包在target目录下被git忽略自行到官网下载nacos。
    放到yshop-clould\server\nacos-server\target\nacos-server.jar下面
    + 访问 http://localhost:8848/nacos/index.html 
    + 默认账号密码都是：nacos
     如图:
     ![nacos](doc/nacos.png "nacos.png")
     
 4.  启动Sentinel: 分布式系统的流量防卫兵
     + 访问 http://localhost:8718/#/login 
     + 默认账号密码都是：sentinel
     如图:
     ![sentinel](doc/sentinel.png "sentinel.png")

    
5. 本地启动(按顺序启动)
     1. [必需]YshopGatewayApplication(网关服务)
     2. [必需]YshopTxManagerApplication(分布式事务控制模块)
     3. [必需]YshopAuthApplication(Oathu2鉴权服务)
     4. [必需]YshopUpmsApplication(后台权限管理服务)
     5. [必需]YshopMallApplication(商城业务模块)
     6. [必需]YshopWeixinApplication(微信业务模块)
     7. [非必需]YshopGenApplication(代码生成模块)
     8. [非必需]co.yixiang.monitor.YshopMonitorApplication(springbootAdmin监控模块)
     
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

### 本地开发 运行

yshop 提供了详细的部署文档 包括开发环境安装、服务端代码运行、前端代码运行等。

请务必**完全按照**文档部署运行章节 进行操作，减少踩坑弯路！！




