package co.yixiang.tx.manager;

import com.codingapi.txlcn.tm.config.EnableTransactionManagerServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author yshop
 */
@SpringBootApplication
@EnableTransactionManagerServer
public class YshopTxManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(YshopTxManagerApplication.class, args);
    }

}
