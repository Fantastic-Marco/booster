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
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <pre>
 *     Mybatis数组,符串互转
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
@MappedTypes(value = {Long[].class})
@MappedJdbcTypes(value = JdbcType.VARCHAR)
public class LongArrayTypeHandler extends BaseTypeHandler<Long[]> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Long[] parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, toString(parameter));
    }

    @Override
    @SneakyThrows
    public Long[] getNullableResult(ResultSet rs, String columnName) {
        String reString = rs.getString(columnName);
        return this.toArray(reString);
    }

    @Override
    @SneakyThrows
    public Long[] getNullableResult(ResultSet rs, int columnIndex) {
        String reString = rs.getString(columnIndex);
        return this.toArray(reString);
    }

    @Override
    @SneakyThrows
    public Long[] getNullableResult(CallableStatement cs, int columnIndex) {
        String reString = cs.getString(columnIndex);
        return this.toArray(reString);
    }

    private Long[] toArray(final String str) {
        if (StringUtils.isBlank(str)) {
            return new Long[0];
        }
        return Stream.of(str.split(StrConstants.COMMA)).map(Long::parseLong).toArray(Long[]::new);
    }

    private String toString(Long[] parameter) {
        return Stream.of(parameter)
                .map(Object::toString)
                .collect(Collectors.joining(StrConstants.COMMA));
    }

}

