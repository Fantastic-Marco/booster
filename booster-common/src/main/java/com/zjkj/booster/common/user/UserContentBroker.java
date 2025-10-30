package com.zjkj.booster.common.user;

import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.common.function.ThrowableRunnable;
import com.zjkj.booster.common.function.ThrowableSupplier;

/**
 * @author zhongym
 */
public class UserContentBroker {

    /**
     * 以某个登录用户的身份运行
     *
     * @param userContent 用户信息
     * @param func
     */
    public static <R> R applyAs(UserContent userContent, ThrowableSupplier<R> func) {
        UserContent pre = UserContentHolder.get();
        try {
            UserContentHolder.set(userContent);
            return func.get();
        } catch (Throwable e) {
            throw new BusinessException(e.getMessage(), e);
        } finally {
            UserContentHolder.set(pre);
        }
    }


    /**
     * 以某个登录用户的身份运行
     *
     * @param userContent 用户信息
     * @param func
     */
    public static void runAs(UserContent userContent, ThrowableRunnable func) {
        applyAs(userContent, () -> {
            func.run();
            return null;
        });
    }

}
