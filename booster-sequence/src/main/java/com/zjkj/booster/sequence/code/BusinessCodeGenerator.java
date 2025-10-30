package com.zjkj.booster.sequence.code;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.function.Supplier;

/**
 * 业务代码生成器
 * 增加规则代码枚举工具类
 *
 * @author : zhongym
 */
@Slf4j
@RequiredArgsConstructor
public class BusinessCodeGenerator {
    private final CacheCommands cacheCommands;
    private final BusinessCodeProperties businessCodeProperties;

    @Value("${spring.application.name:}")
    private String applicationName;

    /**
     * 编号生成。
     *
     * @param codeRule 编号规则类型
     * @return 编号
     */
    public String generate(CodeRule codeRule) {
        Date curDate = new Date();
        String field = String.format("%s%s", codeRule.getCode(), formatDate(curDate, codeRule.getDatePrefix()));
        String key = getRedisKey(codeRule.getKey());
        Long value = cacheCommands.hincrbyOne(key, field);
        return this.prefixCode(field.concat(String.format(codeRule.getIncrRule(), value)));
    }

    /**
     * 批量编号生成
     *
     * @param codeRule 编号规则类型
     * @param len      长度
     * @return 编号集合
     */
    public List<String> generates(final CodeRule codeRule, final int len) {
        if (len <= 1) {
            return List.of(this.generate(codeRule));
        }
        Date curDate = new Date();
        String field = String.format("%s%s", codeRule.getCode(), formatDate(curDate, codeRule.getDatePrefix()));
        String key = getRedisKey(codeRule.getKey());
        Long value = cacheCommands.hincrby(key, field, len);
        final List<String> codes = new ArrayList<>(len);
        for (long indx = value - len + 1; indx <= value; indx ++ ) {
            codes.add(this.prefixCode(field.concat(String.format(codeRule.getIncrRule(), indx))));
        }
        return codes;
    }


    /**
     * 编号生成。
     *
     * @param codeRule 编号规则类型
     * @param supplier 查询数据库最新编号的函数
     * @return
     */
    public String generate(CodeRule codeRule, Supplier<String> supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("supplier不能为空");
        }
        Date curDate = new Date();
        String field = String.format("%s%s", codeRule.getCode(), formatDate(curDate, codeRule.getDatePrefix()));

        String key = getRedisKey(codeRule.getKey());
        // 说明缓存过期。 解决缓存清空、redis迁移等情况导致生成编号异常
        if (!cacheCommands.exists(key)) {
            try {
                rebuildCache(field, curDate, codeRule, supplier);
            } catch (InterruptedException e) {
                log.error("【编号生成异常】key={}, field={}", key, field, e);
            }
        }

        Long value = cacheCommands.hincrbyOne(key, field);
        return this.prefixCode(field.concat(String.format(codeRule.getIncrRule(), value)));
    }

    /**
     * 重新构建缓存
     *
     * @param field
     * @param codeRule
     * @param supplier
     */
    private void rebuildCache(String field, Date curDate, CodeRule codeRule, Supplier<String> supplier) throws InterruptedException {
        Lock lock = cacheCommands.getDistributedMutexLock(getRedisKey(String.format("%s-Lock", codeRule.getKey())));
        boolean isLock = lock.tryLock(5, TimeUnit.SECONDS);
        if (!isLock) {
            throw new BusinessException("编号重建中，请稍后再试");
        }
        try {
            // 1.如果缓存不为空，直接返回
            String key = getRedisKey(codeRule.getKey());
            String cacheField = cacheCommands.hget(key, field);
            if (StrUtil.isNotBlank(cacheField)) {
                return;
            }

            //2.获取编号为空，直接返回
            String code = supplier.get();
            if (StrUtil.isBlank(code)) {
                return;
            }

            //3.如果生成的编号与获取得到的编号前缀不一致，说明时间跨度
            String datePrefix = DateUtil.format(curDate, codeRule.getDatePrefix());
            String codePrefix = String.format("%s%s", codeRule.getCode(), datePrefix);
            if (!StrUtil.startWith(code, codePrefix)) {
                return;
            }

            //4.重新设置增长值到缓存中
            int length = codeRule.getCode().length() + datePrefix.length();
            String incr = StrUtil.sub(code, 0, length);
            cacheCommands.hset(key, field, removePrefix(incr, "0"));
        } finally {
            lock.unlock();
        }
    }

    /**
     * 移除相同的字符串前缀。 比如000003=>3
     */
    private String removePrefix(String str, String prefix) {
        if (!StrUtil.startWith(str, prefix)) {
            return str;
        }
        str = StrUtil.removePrefix(str, prefix);
        return removePrefix(str, prefix);
    }

    /**
     * redis 拼接服务名称
     */
    protected String getRedisKey(String key) {
        return StrUtil.isBlank(this.namespaces()) ? key :
                this.namespaces() + ":" + key;
    }

    protected String namespaces() {
        return  Objects.isNull(this.businessCodeProperties.getNamespaces()) ? applicationName :
                this.businessCodeProperties.getNamespaces();
    }

    private String prefixCode(final String code) {
        final var p = businessCodeProperties.getPrefix();
        if (StrUtil.isBlank(p)) {
            return code;
        }
        return p.concat(code);
    }

    private String formatDate(Date curDate, String datePrefix) {
        if (StrUtil.isBlank(datePrefix)) {
            return "";
        }
        return DateUtil.format(curDate, datePrefix);
    }
}
