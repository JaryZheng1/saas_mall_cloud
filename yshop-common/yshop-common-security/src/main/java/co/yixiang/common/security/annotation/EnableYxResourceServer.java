package co.yixiang.common.security.annotation;


import co.yixiang.common.security.config.SecurityBeanDefinitionRegistrar;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;

import java.lang.annotation.*;

/**
 * @author hupeng
 * <p>
 * 资源服务注解
 */
@Documented
@Inherited
@EnableResourceServer
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Import({SecurityBeanDefinitionRegistrar.class})
public @interface EnableYxResourceServer {

}
