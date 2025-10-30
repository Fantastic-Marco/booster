package com.zjkj.booster.common.tenant;

import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.common.function.ThrowableRunnable;
import com.zjkj.booster.common.function.ThrowableSupplier;

/**
 * <pre>
 *     租户运行时代理
 * </pre>
 * <pre>
 *     例子:
 *     {@code
 *      public class Test {
 *          public static void main(String[] args) {
 *
 *          }
 *          void methodA(){
 *              // 因为某些特殊原因，需要手动指定租户
 *              TenantContextHolder.setTenantId(1);
 *              // do something ...
 *          }
 *          void methodB(){
 *              // 因为某些特殊原因，需要手动指定租户
 *              TenantContextHolder.setTenantId(2);
 *              methodA();
 *              // 此时租户ID已经变成 1
 *              // do something ...
 *          }
 *          // 嵌套设置租户ID会导致租户上下文难以维护,并且很难察觉，容易导致数据错乱。 推荐的写法：
 *          void methodC(){
 *              TenantBroker.runAs(1,() -> {
 *                  // do something ...
 *              });
 *          }
 *          void methodD(){
 *              TenantBroker.runAs(2,() -> {
 *                  methodC();
 *                  // do something ...
 *              });
 *          }
 *      }
 *     }
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/20 下午5:47
 */
public final class TenantBroker {
    private TenantBroker() {
    }

    /**
     * 以某个租户的身份运行
     * <p>
     * 运行完成后，会切换回原来的租户id
     *
     * @param tenantId 租户ID
     * @param func
     */
    public static void runAs(Long tenantId, ThrowableRunnable func) {
        applyAs(tenantId, () -> {
            func.run();
            return null;
        });
    }

    /**
     * 以某个租户的身份运行
     * <p>
     * 运行完成后，会切换回原来的租户id
     *
     * @param tenantId 租户ID
     * @param func
     * @param <T>    返回数据类型
     * @return
     */
    public static <T> T applyAs(Long tenantId, ThrowableSupplier<T> func) {
        final Long pre = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.setTenantId(tenantId);
            return func.get();
        } catch (Throwable e) {
            throw new BusinessException(e);
        } finally {
            TenantContextHolder.setTenantId(pre);
        }
    }

    /**
     * 以非租户的身份运行（查询所有数据）
     * <p>
     * 运行完成后，会切换回原来的租户id
     */
    public static void runAsAll(ThrowableRunnable func) {
        applyAsAll(() -> {
            func.run();
            return null;
        });
    }

    /**
     * 以非租户的身份运行（查询所有数据）
     * <p>
     * 运行完成后，会切换回原来的租户id
     *
     * @param func
     * @param <T>  返回数据类型
     * @return
     */
    public static <T> T applyAsAll(ThrowableSupplier<T> func) {
        final Long pre = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.clear();
            return func.get();
        } catch (Throwable e) {
            throw new BusinessException(e);
        } finally {
            TenantContextHolder.setTenantId(pre);
        }
    }

}
