package co.yixiang.common.core.exception;

/**
 * 验证码错误异常类
 * 
 * @author yshop
 */
public class CaptchaException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    public CaptchaException(String msg)
    {
        super(msg);
    }
}
