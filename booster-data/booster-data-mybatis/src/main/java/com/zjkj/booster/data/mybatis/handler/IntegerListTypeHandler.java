package com.zjkj.booster.data.mybatis.handler;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zjkj.booster.common.constant.StrConstants;
import lombok.SneakyThrows;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <pre>
 *     Mybatis列表,符串互转
 *     <ol>
 *          <li>输出格式：1,2,3</li>
 *          <li>MappedJdbcTypes:数据库中的数据类型</li>
 *         <li>MappedTypes:java中的的数据类型</li>
 *     </ol>
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/21 上午10:27
 */
@MappedTypes(value = {List.class})
@MappedJdbcTypes(value = JdbcType.VARCHAR)
public class IntegerListTypeHandler extends BaseTypeHandler<List<Integer>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Integer> parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, toString(parameter));
    }

    @Override
    @SneakyThrows
    public List<Integer> getNullableResult(ResultSet rs, String columnName) {
        String reString = rs.getString(columnName);
        return this.toArray(reString);
    }

    @Override
    @SneakyThrows
    public List<Integer> getNullableResult(ResultSet rs, int columnIndex) {
        String reString = rs.getString(columnIndex);
        return this.toArray(reString);
    }

    @Override
    @SneakyThrows
    public List<Integer> getNullableResult(CallableStatement cs, int columnIndex) {
        String reString = cs.getString(columnIndex);
        return this.toArray(reString);
    }

    private List<Integer> toArray(final String str) {
        if (StringUtils.isBlank(str)) {
            return new ArrayList<>();
        }
        return Stream.of(str.split(StrConstants.COMMA)).map(Integer::parseInt).collect(Collectors.toList());
    }

    private String toString(List<Integer> parameter) {
        return parameter.stream()
                .map(Object::toString)
                .collect(Collectors.joining(StrConstants.COMMA));
    }

}

