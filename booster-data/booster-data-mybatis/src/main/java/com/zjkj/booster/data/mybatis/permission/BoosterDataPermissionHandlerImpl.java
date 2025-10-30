package com.zjkj.booster.data.mybatis.permission;

import com.zjkj.booster.core.provider.OwnerIdProvider;
import com.zjkj.booster.data.mybatis.config.BoosterDataPermissionProperties;
import com.zjkj.booster.data.mybatis.config.TableProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhongym
 */
@RequiredArgsConstructor
public class BoosterDataPermissionHandlerImpl implements BoosterDataPermissionHandler {
    private final OwnerIdProvider ownerIdProvider;
    private final BoosterDataPermissionProperties properties;

    @Override
    public boolean isEnable() {
        DataPermissionContext context = DataPermissionContext.getContext();
        if (context != null) {
            return context.isEnable();
        }
        return properties.isGlobal();
    }

    @Override
    public List<Serializable> getOwnerIds() {
        return ownerIdProvider.get();
    }

    @Override
    public String getColumn(String tableName) {
        String column = getColumn(contextTables(), tableName);
        if (StringUtils.hasText(column)) {
            return column;
        }
        column = getColumn(properties.getTables(), tableName);
        if (StringUtils.hasText(column)) {
            return column;
        }
        return properties.getDefaultColumn();
    }

    @Override
    public boolean matchTable(String tableName) {
        // 单独配置的表
        return contextTables().stream()
                .anyMatch(it -> equalsTable(tableName, it.getTableName())) ||
                // 全局配置的表
                properties.getTables().stream()
                        .anyMatch(it -> equalsTable(tableName, it.getTableName()));
    }

    public String getColumn(List<TableProperties> tables, String tableName) {
        for (TableProperties table : tables) {
            if (equalsTable(tableName, table.getTableName())) {
                return table.getColumnName();
            }
        }
        return null;
    }

    private List<TableProperties> contextTables() {
        DataPermissionContext context = DataPermissionContext.getContext();
        return context != null ? context.getTables() : List.of();
    }

    private boolean equalsTable(String sqlTable, String configTable) {
        // select * from table
        if (sqlTable.equalsIgnoreCase(configTable)) {
            return true;
        }
        // select * from `table`
        return sqlTable.replace("`", "").equalsIgnoreCase(configTable);
    }


}
