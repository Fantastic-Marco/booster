package com.zjkj.booster.common.user;

/**
 * 用户信息存储器
 *
 * @author zhong
 */
public class UserContentHolder {

    private static ThreadLocal<UserContent> TOKEN_HOLDER = new InheritableThreadLocal<>();

    static {
        try {
            // 如果引用ttl，优先使用阿里ttl
            TOKEN_HOLDER = (ThreadLocal<UserContent>) Class.forName("com.alibaba.ttl.TransmittableThreadLocal").getDeclaredConstructor().newInstance();
        } catch (Exception ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends UserContent> T get() {
        return (T) TOKEN_HOLDER.get();
    }

    public static void set(UserContent token) {
        TOKEN_HOLDER.set(token);
    }

    public static void clean() {
        TOKEN_HOLDER.remove();
    }
}