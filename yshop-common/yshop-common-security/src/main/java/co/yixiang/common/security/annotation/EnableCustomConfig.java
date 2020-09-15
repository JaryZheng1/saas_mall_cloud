package co.yixiang.common.security.annotation;

import java.lang.annotation.*;

import co.yixiang.common.security.feign.OAuth2FeignConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import co.yixiang.common.security.config.ApplicationConfig;


@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
// 表示通过aop框架暴露该代理对象,AopContext能够访问
@EnableAspectJAutoProxy(exposeProxy = true)
// 指定要扫描的Mapper类的包的路径
@MapperScan("co.yixiang.**.mapper")
// 开启线程异步执行
@EnableAsync
// 自动加载类
@Import({  OAuth2FeignConfig.class, ApplicationConfig.class })
public @interface EnableCustomConfig
{

}
