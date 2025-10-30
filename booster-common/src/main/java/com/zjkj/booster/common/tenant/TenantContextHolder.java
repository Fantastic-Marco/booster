package com.zjkj.booster.common.tenant;

/**
 * <pre>
 *     租户工具类
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/20 下午5:36
 */
public final class TenantContextHolder {
    private TenantContextHolder() {
    }

    private static ThreadLocal<Long> THREAD_LOCAL_TENANT = new InheritableThreadLocal<>();


    static {
        try {
            // 如果引用ttl，优先使用阿里ttl
            THREAD_LOCAL_TENANT = (ThreadLocal<Long>) Class.forName("com.alibaba.ttl.TransmittableThreadLocal").getDeclaredConstructor().newInstance();
        } catch (Exception ignored) {
        }
    }

    /**
     * TTL 设置租户ID<br/>
     * <b>谨慎使用此方法,避免嵌套调用。尽量使用 {@code TenantBroker} </b>
     *
     * @param tenantId
     * @see TenantBroker
     */
    public static void setTenantId(Long tenantId) {
        THREAD_LOCAL_TENANT.set(tenantId);
    }


    /**
     * 获取TTL中的租户ID
     *
     * @return
     */
    public static Long getTenantId() {
        return THREAD_LOCAL_TENANT.get();
    }


    public static void clear() {
        THREAD_LOCAL_TENANT.remove();
    }

}
