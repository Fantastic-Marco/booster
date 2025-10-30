package com.zjkj.booster.data.mybatis.permission;

import com.zjkj.booster.common.function.ThrowableSupplier;
import com.zjkj.booster.data.mybatis.config.TableProperties;
import com.zjkj.booster.data.mybatis.exception.DataPermissionException;
import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * SQL重写上下文
 *
 * @author Nate
 */
@Data
public class DataPermissionContext {
    private static final ThreadLocal<DataPermissionContext> THREAD_LOCAL = new ThreadLocal<>();

    public DataPermissionContext(boolean enable, List<TableProperties> tables) {
        this.enable = enable;
        this.tables = tables == null ? Collections.emptyList() : tables;
    }

    private boolean enable;
    /**
     * 需要重写的表
     */
    private List<TableProperties> tables;


    public static DataPermissionContext getContext() {
        return THREAD_LOCAL.get();
    }

    public static void setCurrentContext(DataPermissionContext context) {
        if (context == null) {
            clearCurrentContext();
        } else {
            THREAD_LOCAL.set(context);
        }
    }

    public static void clearCurrentContext() {
        THREAD_LOCAL.remove();
    }


    /**
     * 在开启数据权限环境执行操作
     */
    public static <T> T invokeWithinDataPermission(ThrowableSupplier<T> action) throws Throwable {
        return invokeWithinDataPermission(true, Collections.emptyList(), action);
    }


    /**
     * 在开启数据权限环境执行操作
     *
     * @param action 需要执行的操作
     * @param enable 是否开启数据权限
     * @param tables 需求开启的表
     * @return 执行的结果
     */
    public static <T> T invokeWithinDataPermission(boolean enable, List<TableProperties> tables, ThrowableSupplier<T> action) throws Throwable {
        DataPermissionContext old = DataPermissionContext.getContext();
        try {
            DataPermissionContext context = new DataPermissionContext(enable, tables);
            DataPermissionContext.setCurrentContext(context);
            //执行
            return action.get();
        } finally {
            DataPermissionContext.setCurrentContext(old);
        }
    }

}
