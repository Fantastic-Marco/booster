package com.zjkj.booster.util.spring.web;

import com.zjkj.booster.util.spring.context.SpringContextHolder;
import lombok.experimental.UtilityClass;
import org.springframework.context.MessageSource;

import java.util.Locale;

/**
 * <pre>
 *     i18n 工具类
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/17 下午2:59
 */
@UtilityClass
public class MsgUtils {

    /**
     * 通过code 获取中文错误信息
     * @param code
     * @return
     */
    public String getMessage(String code) {
        MessageSource messageSource = SpringContextHolder.getBean("boosterMessageSource");
        return messageSource.getMessage(code, null, Locale.CHINA);
    }

    /**
     * 通过code 和参数获取中文错误信息
     * @param code
     * @return
     */
    public String getMessage(String code, Object... objects) {
        MessageSource messageSource = SpringContextHolder.getBean("boosterMessageSource");
        return messageSource.getMessage(code, objects, Locale.CHINA);
    }

    /**
     * security 通过code 和参数获取中文错误信息
     * @param code
     * @return
     */
    public String getSecurityMessage(String code, Object... objects) {
        MessageSource messageSource = SpringContextHolder.getBean("securityMessageSource");
        return messageSource.getMessage(code, objects, Locale.CHINA);
    }

}
