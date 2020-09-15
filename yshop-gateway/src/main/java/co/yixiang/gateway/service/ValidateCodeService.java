package co.yixiang.gateway.service;

import java.io.IOException;
import co.yixiang.common.core.exception.CaptchaException;
import co.yixiang.common.core.web.domain.AjaxResult;

/**
 * 验证码处理
 * 
 * @author yshop
 */
public interface ValidateCodeService
{
    /**
     * 生成验证码
     */
    public AjaxResult createCapcha() throws IOException, CaptchaException;

    /**
     * 校验验证码
     */
    public void checkCapcha(String key, String value) throws CaptchaException;
}
