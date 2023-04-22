package co.yixiang.mall.biz;

import co.yixiang.common.core.utils.SpringContextHolder;
import co.yixiang.common.security.annotation.EnableYshopFeignClients;
import co.yixiang.common.security.annotation.EnableCustomConfig;
import co.yixiang.common.security.annotation.EnableYxResourceServer;
import co.yixiang.common.xxljob.annotation.EnableXxlJob;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

/**
 * 后台管理模块
 *
 * @author yshop
 */
@EnableCustomConfig
@EnableYxResourceServer
@EnableYshopFeignClients
@EnableDiscoveryClient
@SpringBootApplication
@EnableXxlJob
public class YshopMallApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(YshopMallApplication.class, args);
        System.out.println(
                        "              __                  \n" +
                        "  __ __ ___  / /  ___   ___       \n" +
                        " / // /(_-< / _ \\/ _ \\ / _ \\   \n" +
                        " \\_, //___//_//_/\\___// .__/    \n" +
                        "/___/                /_/          \n "+

                        "\n意象yshop电商系统商城服务启动成功 \n官网：https://www.yixiang.co 提供技术支持ﾞ  \n");

    }
    @Bean
    public SpringContextHolder springContextHolder() {
        return new SpringContextHolder();
    }
}
