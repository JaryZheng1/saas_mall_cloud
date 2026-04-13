## 数据库初始化
* 使用sql/v1.4的sql进行初始化
* nacos的数据库配置需要更改：
* 127.0.0.1:3306替换
* localhost:3306替换
* 数据库账号密码在nacos，localhost:8848/上修改并发布：application,xxl-job-admin

## rabbit mq初始化
* 更换ip，配置host和账号密码

## redis初始化
* 更换ip，配置db和密码

## 开启nacos
* cd .\server\nacos-server\bin
* #### 集群启动
* .\startup.cmd
* #### 单机启动
* .\startup.cmd -m standalone
* 访问 http://localhost:8848/nacos/index.html
* 默认账号密码都是：nacos

## 启动seata分布式事务
* cd .\server\seata-server\bin
* .\seata-server.bat
* 需要增加配置到nacos

## 启动Sentinel: 分布式系统的流量防卫兵
* cd .\server\sentinel
* .\Sentinel.bat
* 访问 http://localhost:8718/#/login
* 默认账号密码都是：sentinel

## 本地应用启动(按顺序启动)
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
