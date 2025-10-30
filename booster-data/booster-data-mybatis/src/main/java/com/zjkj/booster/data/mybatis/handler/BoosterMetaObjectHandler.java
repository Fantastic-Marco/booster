package com.zjkj.booster.data.mybatis.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.zjkj.booster.common.enums.Bool;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.util.ClassUtils;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Function;

/**
 * <pre>
 *     MybatisPlus 自动填充配置
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/21 上午11:52
 */
@Slf4j
public class BoosterMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        if (log.isDebugEnabled()) {
            log.debug("mybatis plus start insert fill ....");
        }
        LocalDateTime now = LocalDateTime.now();
        // 审计字段自动填充
        fillValIfNullByName("createdTime", now, metaObject, true, false);
        fillValIfNullByName("revisedTime", now, metaObject, true, false);
        fillValIfNullByName("creatorName", getUserName(), metaObject, true, false);
        fillValIfNullByName("reviserName", getUserName(), metaObject, true, false);
        fillValIfNullByName("creatorId", getUserId(), metaObject, true, false);
        fillValIfNullByName("reviserId", getUserId(), metaObject, true, false);

        // 删除标记自动填充
        fillValIfNullByName("isDeleted", Bool.NO.getCode(), metaObject, true, false);
        fillValIfNullByName("deleted", Bool.NO.getCode(), metaObject, true, false);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (log.isDebugEnabled()) {
            log.debug("mybatis plus start update fill ....");
        }
        fillValIfNullByName("revisedTime", LocalDateTime.now(), metaObject, false, true);
        fillValIfNullByName("reviserName", getUserName(), metaObject, false, true);
        fillValIfNullByName("reviserId", getUserId(), metaObject, false, true);
    }


    /**
     * 填充值，先判断是否有手动设置，优先手动设置的值，例如：job必须手动设置
     *
     * @param fieldName  属性名
     * @param fieldVal   属性值
     * @param metaObject MetaObject
     * @param isInsert   true为插入，false为更新
     * @param isCover    是否覆盖原有值,避免更新操作手动入参
     */
    protected void fillValIfNullByName(String fieldName, Object fieldVal, MetaObject metaObject, boolean isInsert, boolean isCover) {
        //  如果填充值为空
        if (fieldVal == null) {
            return;
        }
        // 该字段是否标记填充
        TableFieldInfo fieldInfo = findTableFieldInfo(metaObject, fieldName);
        if (fieldInfo == null || !isWithFill(fieldInfo, isInsert)) {
            return;
        }
        //  如果用户有手动设置的值
        Object userSetValue = metaObject.getValue(fieldName);
        if (userSetValue != null && !isCover) {
            return;
        }
        //  field 类型相同时设置
        Class<?> getterType = metaObject.getGetterType(fieldName);
        if (ClassUtils.isAssignableValue(getterType, fieldVal)) {
            metaObject.setValue(fieldName, fieldVal);
        }
    }

    private boolean isWithFill(TableFieldInfo fieldInfo, boolean isInsert) {
        if (isInsert) {
            return fieldInfo.isWithInsertFill();
        }
        return fieldInfo.isWithUpdateFill();
    }

    private TableFieldInfo findTableFieldInfo(MetaObject metaObject, String fieldName) {
        TableInfo tableInfo = findTableInfo(metaObject);
        if (tableInfo == null) {
            return null;
        }
        return tableInfo.getFieldList().stream()
                .filter(j -> j.getProperty().equals(fieldName))
                .findFirst()
                .orElse(null);
    }

    protected String getUserName() {
        return this.getUserContent(UserContent::getCurrentUserName);
    }

    protected Long getUserId() {
        return this.getUserContent(UserContent::getCurrentUserId);
    }

    /**
     * 获取当前用户信息
     * @see <a href="https://gitlab.yunbanfang.cn/backend/booster/-/issues/8">获取用户信息UserContent为空提示</a>
     * @param mapper 转换
     * @return 用户信息
     */

    protected <R> R getUserContent(Function<UserContent, R> mapper) {
        final var userContent = UserContentHolder.get();
        if (Objects.isNull(userContent)) {
            log.warn("自动填充获取当前用户信息为空,请确认当前操作环境");
            return null;
        }
        return mapper.apply(userContent);
    }
}