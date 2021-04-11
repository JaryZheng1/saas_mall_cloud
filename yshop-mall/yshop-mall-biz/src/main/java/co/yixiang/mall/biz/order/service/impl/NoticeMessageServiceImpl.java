package co.yixiang.mall.biz.order.service.impl;

import co.yixiang.mall.biz.order.service.NoticeMessageService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Log4j2
@Component
public class NoticeMessageServiceImpl implements NoticeMessageService {

    //直接装配一个桥 用来连接rabbit
    @Autowired
    private StreamBridge streamBridge;

    /**
     * 规则
     * 输入:    <方法名> + -in- + <index>
     * 输出:    <方法名> + -out- + <index>
     * @param method
     * @param t
     */
    @Override
    public void orderNoticeSend(String method, Object t) {
        streamBridge.send(method, t);
        log.info("消息:{}发送成功",method);
    }
}
