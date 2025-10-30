package com.zjkj.booster.data.mybatis.logging;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zjkj.booster.data.mybatis.config.BoosterMybatisProperties;
import com.zjkj.booster.logging.trace.LogTracker;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.skywalking.apm.toolkit.trace.RunnableWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.text.DateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;

/**
 * 打印sql拦截器
 *
 * @author zhongym
 */
@Setter
@Accessors(chain = true)
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query", args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class})
})
public class PrintSqlInterceptor implements Interceptor {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private static final int MAX_SQL_LENGTH = 3072;

    private static final ExecutorService PRINT_SQL_EXECUTOR =
            new ThreadPoolExecutor(1, 10, 0, TimeUnit.MILLISECONDS,
                    new LinkedBlockingDeque<>(2048), new ThreadPoolExecutor.CallerRunsPolicy());

    private static DateFormat formatter = DateFormat.getDateTimeInstance(DateFormat.DEFAULT, DateFormat.DEFAULT, Locale.CHINA);

    private BoosterMybatisProperties boosterMybatisProperties;

    public PrintSqlInterceptor(){
    }

    public PrintSqlInterceptor(BoosterMybatisProperties boosterMybatisProperties) {
        this.boosterMybatisProperties = boosterMybatisProperties;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (boosterMybatisProperties == null || !boosterMybatisProperties.isAllowPrintMybatisSql()) {
            return invocation.proceed();
        }
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        BoundSql boundSql;
        if (invocation.getArgs().length > 4) {
            boundSql = (BoundSql) invocation.getArgs()[5];
        } else {
            Object parameter = invocation.getArgs()[1];
            boundSql = mappedStatement.getBoundSql(parameter);
        }
        String sqlId = mappedStatement.getId();
        Configuration configuration = mappedStatement.getConfiguration();

        long start = System.currentTimeMillis();
        Object returnValue = invocation.proceed();
        long end = System.currentTimeMillis();

        long time = (end - start);
        if (time > 1) {
            handleSqlPrintAsync(configuration, boundSql, sqlId, time);
        }
        return returnValue;
    }

    /**
     * 转义
     *
     * @param obj
     * @return
     */
    private static String getParameterValueAndEscape(Object obj) {
        String value = getParameterValue(obj);
        value = Matcher.quoteReplacement(value);
        return value;
    }

    private static String getParameterValue(Object obj) {
        if (null == obj) {
            return "";
        }

        if (obj instanceof String) {
            return "'" + obj + "'";
        } else if (obj instanceof Date) {
            return "'" + formatter.format((Date) obj) + "'";
        } else if (obj instanceof LocalDateTime || obj instanceof LocalDate) {
            return "'" + obj + "'";
        } else {
            return obj.toString();
        }
    }

    private static String showSql(Configuration configuration, BoundSql boundSql, String sql) {
        Object parameterObject = boundSql.getParameterObject();
        List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
        if (CollectionUtils.isEmpty(parameterMappings) || parameterObject == null) {
            return sql;
        }
        if (configuration.getTypeHandlerRegistry().hasTypeHandler(parameterObject.getClass())) {
            sql = sql.replaceFirst("\\?", getParameterValueAndEscape(parameterObject));
        } else {
            MetaObject metaObject = configuration.newMetaObject(parameterObject);
            for (ParameterMapping parameterMapping : parameterMappings) {
                String propertyName = parameterMapping.getProperty();
                if (metaObject.hasGetter(propertyName)) {
                    Object obj = metaObject.getValue(propertyName);
                    sql = sql.replaceFirst("\\?", getParameterValueAndEscape(obj));
                } else if (boundSql.hasAdditionalParameter(propertyName)) {
                    Object obj = boundSql.getAdditionalParameter(propertyName);
                    sql = sql.replaceFirst("\\?", getParameterValueAndEscape(obj));
                }
            }
        }
        //处理字段串的长度问题
        if (StringUtils.isNotBlank(sql) && sql.length() > MAX_SQL_LENGTH) {
            int len = sql.length();
            sql = sql.substring(0, MAX_SQL_LENGTH);
            sql = sql.concat("... more than ").concat(Integer.toString(len)).concat(" characters");
        }
        return sql;
    }

    private void handleSqlPrintAsync(Configuration configuration, BoundSql boundSql, String sqlId, long time) {
        Map<String, String> stringMap = LogTracker.getTrackSettings();
        PRINT_SQL_EXECUTOR.execute(RunnableWrapper.of(() -> {
            LogTracker.setTrackSettings(stringMap);
            String sql = getSql(configuration, boundSql, sqlId, time);
            logger.info(sql);
        }));
    }

    private String getSql(Configuration configuration, BoundSql boundSql, String sqlId, long time) {
        String sql = boundSql.getSql().replaceAll("[\\s]+", " ");
        String statement = showSql(configuration, boundSql, sql);
        return "{" +
                "\"id\":\"" + sqlId + "\"," +
                "\"sql\":\"" + statement + "\"," +
//                "\"statement\":\"" + statement + "\"," +
                "\"duration\":\"" + time + "\"" +
                "}";
    }


}
