package co.yixiang.weixin.biz;

import co.yixiang.common.security.annotation.EnableYxResourceServer;
import co.yixiang.common.security.annotation.EnableCustomConfig;
import co.yixiang.common.security.annotation.EnableYxFeignClients;
//import co.yixiang.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 后台管理模块
 *
 * @author yshop
 */
@EnableCustomConfig
@EnableFeignClients(value = {
        "co.yixiang"
})
@SpringCloudApplication
@EnableYxResourceServer
public class YshopWeixinApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(YshopWeixinApplication.class, args);
        System.out.println(
                        "              __                  \n" +
                        "  __ __ ___  / /  ___   ___       \n" +
                        " / // /(_-< / _ \\/ _ \\ / _ \\   \n" +
                        " \\_, //___//_//_/\\___// .__/    \n" +
                        "/___/                /_/          \n "+

                        "\n意象yshop电商系统商城服务启动成功 \n官网：https://www.yixiang.co 提供技术支持ﾞ  \n");
    }
}
