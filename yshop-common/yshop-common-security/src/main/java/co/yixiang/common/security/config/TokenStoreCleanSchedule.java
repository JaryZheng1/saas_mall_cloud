package co.yixiang.common.security.config;

import co.yixiang.common.core.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;

/**
 * 清理Redis ZADD 过期 token
 *
 * @author yshop
 * @date 2022-06-18
 */
@Slf4j
@EnableScheduling
@ConditionalOnBean(AuthorizationServerConfigurerAdapter.class)
public class TokenStoreCleanSchedule {

	@Scheduled(cron = "@hourly")
	public void doMaintenance() {
		CustomRedisTokenStore tokenStore = SpringContextHolder.getBean(CustomRedisTokenStore.class);
		long maintenance = tokenStore.doMaintenance();
		log.info("清理Redis ZADD 过期 token 数量: {}", maintenance);
	}

}
