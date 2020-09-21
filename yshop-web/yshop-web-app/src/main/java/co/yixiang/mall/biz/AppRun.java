package co.yixiang.mall.biz;

import co.yixiang.common.core.utils.SpringContextHolder;
import co.yixiang.common.security.annotation.EnableCustomConfig;
import co.yixiang.common.security.annotation.EnableYxResourceServer;
import com.binarywang.spring.starter.wxjava.miniapp.config.WxMaAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

/**
 * @author hupeng
 * @date 2019/10/1 9:20:19
 */
@EnableCustomConfig
@EnableFeignClients(value = {
        "co.yixiang"
})
@SpringCloudApplication
@EnableYxResourceServer
@MapperScan(basePackages ={"co.yixiang.mall.biz.*.mapper"})
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class , WxMaAutoConfiguration.class})
public class AppRun {

    public static void main(String[] args) {
        SpringApplication.run(AppRun.class, args);

        System.out.println(
                    "              __                  \n" +
                    "  __ __ ___  / /  ___   ___       \n" +
                    " / // /(_-< / _ \\/ _ \\ / _ \\   \n" +
                    " \\_, //___//_//_/\\___// .__/    \n" +
                    "/___/                /_/          \n "+

                    "\n意象yshop电商系统移动端API启动成功 \n官网：https://www.yixiang.co 提供技术支持ﾞ  \n");
    }

    @Bean
    public SpringContextHolder springContextHolder() {
        return new SpringContextHolder();
    }
}
