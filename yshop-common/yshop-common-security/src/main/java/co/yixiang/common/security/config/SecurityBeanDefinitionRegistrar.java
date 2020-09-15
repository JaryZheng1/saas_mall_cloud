package co.yixiang.common.security.config;

import co.yixiang.common.core.constant.ShopConstants;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

/**
 * @author hupeng
 */

public class SecurityBeanDefinitionRegistrar implements ImportBeanDefinitionRegistrar {
	/**
	 * 根据注解值动态注入资源服务器的相关属性
	 *
	 * @param metadata 注解信息
	 * @param registry 注册器
	 */
	@Override
	public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
		//String aa = "resourceServerConfigurerAdapter";
		if (registry.isBeanNameInUse(ShopConstants.RESOURCE_SERVER_CONFIGURER)) {
			//log.warn("本地存在资源服务器配置，覆盖默认配置:" + aa);
			return;
		}

		GenericBeanDefinition beanDefinition = new GenericBeanDefinition();
		beanDefinition.setBeanClass(ResourceServerConfig.class);
		registry.registerBeanDefinition(ShopConstants.RESOURCE_SERVER_CONFIGURER, beanDefinition);

	}
}
