## nacos2.1.0配置说明

- 除了执行nacos2.0.x升级的sql之外，还需要在nacos（application-dev.yml）配置中添加如下配置：
- mvc:
  pathmatch:
  matching-strategy: ant_path_matcher
- 如图：
  ![nacosConfig](../doc/nacosConfig.png "nacosConfig.png")
