package co.yixiang.mall.biz.service.admin.order.service;

public interface NoticeMessageService {

    /**
     * 模板消息通知
     * @param method
     * @param t
     */
    void orderNoticeSend(String method, Object t);
}
