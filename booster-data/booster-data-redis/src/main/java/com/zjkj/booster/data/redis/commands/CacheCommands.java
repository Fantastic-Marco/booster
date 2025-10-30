package com.zjkj.booster.data.redis.commands;

import com.zjkj.booster.common.exception.UncheckedException;
import com.zjkj.booster.common.function.ThrowableFunction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * @author itfinally
 */
@RequiredArgsConstructor
public class CacheCommands {
    public static final String REDIS_SYMBOL = ":";
    private static final String OK = "OK";

    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redissonClient;


    /**
     * 设置一个普通 key / value
     *
     * @param key   key
     * @param value value
     */
    public void set(String key, String value) {
        stringRedisTemplate.boundValueOps(key)
                .set(value);
    }

    /**
     * 设置一个带有时限的 key / value
     *
     * @param key            key
     * @param value          value
     * @param expiresSeconds 该 key 的存活时间, 以 "秒" 作为时间单位
     */
    public void set(String key, String value, long expiresSeconds) {
        stringRedisTemplate.boundValueOps(key)
                .set(value, expiresSeconds, TimeUnit.SECONDS);
    }

    /**
     * 设置一个带有时限的 key / value
     *
     * @param key     key
     * @param value   value
     * @param expires 该 key 的存活时间
     * @param expires 存活时间的单位
     */
    public void set(String key, String value, long expires, TimeUnit unit) {
        stringRedisTemplate.boundValueOps(key)
                .set(value, expires, unit);
    }

    /**
     * key如果存在 则设置value
     */
    public Boolean setIfPresent(String key, String value) {
        return stringRedisTemplate.boundValueOps(key)
                .setIfPresent(value);
    }


    /**
     * key如果存在 则 设置一个带有时限的 key / value
     */
    public Boolean setIfPresent(String key, String value, int expires, TimeUnit unit) {
        return stringRedisTemplate.boundValueOps(key)
                .setIfPresent(value, expires, unit);
    }

    /**
     * key如果不存在 则 设置value
     */
    public Boolean setIfAbsent(String key, String value) {
        return stringRedisTemplate.boundValueOps(key)
                .setIfAbsent(value);
    }

    /**
     * key如果不存在 则 设置一个带有时限的 key / value
     **/
    public Boolean setIfAbsent(String key, String value, int expires, TimeUnit unit) {
        return stringRedisTemplate.boundValueOps(key)
                .setIfAbsent(value, expires, unit);
    }


    /**
     * key不存在 则 设置一个带有时限的 key / value
     *
     * @param key            key
     * @param value          value
     * @param expiresSeconds 该 key 的存活时间, 以 "秒" 作为时间单位
     * @see #setIfAbsent(String, String, int, TimeUnit)
     */
    @Deprecated
    public boolean notExistBeSet(String key, String value, Long expiresSeconds) {
        Boolean result = stringRedisTemplate.boundValueOps(key)
                .setIfAbsent(value, expiresSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 获取 key 对应的 value
     *
     * @param key key
     * @return key 对应的 value , 或 null
     */
    public String get(String key) {
        return stringRedisTemplate.boundValueOps(key).get();
    }

    /**
     * 获取 key 对应的 value, 没有值时触发 {@param loader} 进行更新并获取 value
     * <p>
     * 加载器不能返回 null 值
     *
     * @param key    key
     * @param expire 该 key 的存活时间
     * @param unit   该 key 的存活时间单位
     * @param loader 值的加载函数, redis 不存在对应的 key 时触发
     * @return key 对应的 value
     */
    public String getOrLoad(String key, long expire, TimeUnit unit, Function<String, String> loader) {
        // 首次获取
        String value = get(key);
        if (value != null) {
            return value;
        }

        RLock lock = getDistributedMutexLock("loader_lock:" + key);
        lock.lock();
        try {
            // 二次获取
            value = get(key);
            if (value != null) {
                return value;
            }
            // 加载
            String newValue = loader.apply(key);
            if (newValue == null) {
                throw new NullPointerException("Loader 返回的值不允许为 null");
            }
            // 更新
            set(key, newValue, expire, unit);
            // 返回新值
            return newValue;
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 获取 key 对应的 value, 没有值时触发 {@param loader} 进行更新并获取 value
     * <p>
     * 加载器不能返回 null 值
     *
     * @param key    key
     * @param loader 值的加载函数, redis 不存在对应的 key 时触发
     * @return key 对应的 value
     */
    public String get(String key, ThrowableFunction<String, String> loader) {
        return get(key, TimeUnit.HOURS.toSeconds(1), loader);
    }

    /**
     * 获取 key 对应的 value, 没有值时触发 {@param loader} 进行更新并获取 value
     * <p>
     * 加载器不能返回 null 值
     *
     * @param key           key
     * @param expireSeconds 该 key 的存活时间, 以 "秒" 作为时间单位
     * @param loader        值的加载函数, redis 不存在对应的 key 时触发
     * @return key 对应的 value
     */
    public String get(String key, long expireSeconds, ThrowableFunction<String, String> loader) {
        try {
            Long ttl = ttl(key);

            String updateScript = "local expireSeconds = tonumber(ARGV[2]); " +
                    "if (expireSeconds > 0) then " +
                    "  redis.call('set', KEYS[1], ARGV[1], 'EX', expireSeconds); " +
                    "else " +
                    "  redis.call('set', KEYS[1], ARGV[1]); " +
                    "end; " +

                    "return redis.call('get', KEYS[1]); ";

            // 以往的缓存更新往往是断崖式更新, 即缓存失效后所有线程均需阻塞等待缓存重新装载.
            // 这样会导致缓存失效后服务负载出现尖刺, 下列代码用于解决上述问题, 平稳加载缓存.
            int gap = 3;
            if (ttl > 0 && ttl < expireSeconds / gap) {
                String updateLockKey = "redis-ops:{" + key + "}";

                Boolean opsState = notExistBeSet(updateLockKey, "updateMark", 15L);

                if (Boolean.TRUE.equals(opsState)) {
                    String newVal = loader.apply(key);

                    String execute = executeScript(updateScript,
                            List.of(key),
                            newVal, Long.toString(expireSeconds));
                    stringRedisTemplate.delete(updateLockKey);

                    return execute;
                }
            }

            String val = get(key);

            if (Objects.nonNull(val)) {
                return val;
            }

            // 不存在 key 则开始原子更新数据, 多个进程同时更新只有一个成功, 其他进程的值将会舍弃
            String newVal = loader.apply(key);

            if (Objects.isNull(newVal)) {
                throw new NullPointerException("Loader 返回的值不允许为 null");
            }

            String script = "if (redis.call('exists', KEYS[1]) == 1) then " +
                    "  return redis.call('get', KEYS[1]); " +
                    "end; " +

                    updateScript;

            return executeScript(script,
                    List.of(key),
                    newVal, Long.toString(expireSeconds));

        } catch (Throwable e) {
            throw new UncheckedException(e);
        }
    }

    /**
     * 删除指定的 key 及其 value, 请勿重复删除, 否则会报错
     *
     * @param keys 需要删除的 key
     * @return 删除 key 的数量
     */
    public Long del(String... keys) {
        return stringRedisTemplate.delete(Arrays.asList(keys));
    }


    /**
     * 如果给出key的value相等，则删除
     *
     * @param key   需要删除的 key
     * @param value 需要删除key对应的值
     * @return 是否成功
     */
    public Long deleteIfEquals(String key, String value) {
        String unlockLua = "if redis.call('get',KEYS[1]) == ARGV[1] " +
                "then " +
                "    return redis.call('del',KEYS[1]) " +
                "else " +
                "    return 0 " +
                "end ";
        return executeScript(
                Long.class,
                unlockLua,
                List.of(key),
                value
        );
    }


    /**
     * 列出当前已存在的 key
     *
     * @param pattern redis 内的搜索表达式
     * @return 返回符合表达式的已存在的 key
     */
    public List<String> keys(String pattern) {
        Set<String> keys = stringRedisTemplate.keys(pattern);
        return keys == null ? List.of() : new ArrayList<>(keys);
    }

    /**
     * 判断指定的 key 是否已存在
     *
     * @param keys key 名称
     * @return true 则表示指定的 key 全部存在, 否则为 false
     */
    public boolean exists(String... keys) {
        // framework 中实现和注释行为不一至
        return stringRedisTemplate.countExistingKeys(Arrays.asList(keys)) > 0;

    }

    /**
     * 获取指定的 Key 的剩余存活时间, 按毫秒计算
     *
     * @param key Key 名称
     * @return -2 表示 Key 不存在, -1 表示 Key 存在但永久存活, 大于等于 0 则表示 Key 的剩余存活时间
     */
    public Long pttl(String key) {
        return stringRedisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
    }


    /**
     * 获取指定的 Key 的剩余存活时间, 按秒计算
     *
     * @param key Key 名称
     * @return -2 表示 Key 不存在, -1 表示 Key 存在但永久存活, 大于等于 0 则表示 Key 的剩余存活时间
     */
    public Long ttl(String key) {
        return stringRedisTemplate.getExpire(key);
    }

    /**
     * 对指定的 Key 设置存活时间
     *
     * @param key     Key 名称
     * @param seconds 存活时间, 按秒计算
     * @return true 即设置成功, 否则为 false
     */
    public Boolean expire(String key, long seconds) {
        return stringRedisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }

    /**
     * 从list右边添加多个元素
     *
     * @param key    Key 名称
     * @param values 元素值
     * @return 当前list的长度
     */
    public Long rpush(String key, String... values) {
        return stringRedisTemplate.boundListOps(key)
                .rightPushAll(values);
    }

    /**
     * 将一个或多个值 value 插入到列表 key 的表头
     *
     * @param key    redisKey
     * @param values 元素
     * @return 当前list的长度
     */
    public Long lpush(String key, String... values) {
        return stringRedisTemplate.boundListOps(key)
                .leftPushAll(values);
    }


    /**
     * 从list左边移除并返回一个元素
     *
     * @param key Key 名称
     * @return 元素值
     */
    public String lpop(String key) {
        return stringRedisTemplate.boundListOps(key)
                .leftPop();
    }

    /**
     * 从list右边移除并返回一个元素
     *
     * @param key Key 名称
     * @return 元素值
     */
    public String rpop(String key) {
        return stringRedisTemplate.boundListOps(key)
                .rightPop();
    }

    /**
     * 对一个列表进行修剪(trim)，就是说，让列表只保留指定区间内的元素，不在指定区间之内的元素都将被删除
     *
     * @param key   Key 名称
     * @param start 开始范围
     * @param stop  结束范围
     * @return OK
     */
    public String ltrim(String key, long start, long stop) {
        stringRedisTemplate.boundListOps(key)
                .trim(start, stop);
        return OK;
    }


    /**
     * list的长度
     *
     * @param key Key 名称
     * @return 列表当前的长度
     */
    public Long llen(String key) {
        return stringRedisTemplate.boundListOps(key)
                .size();
    }

    /**
     * 获取列表指定范围的所有元素
     *
     * @param key   Key 名称
     * @param start 开始索引
     * @param stop  结束索引
     * @return 元素列表
     */
    public List<String> lrange(String key, long start, long stop) {
        return stringRedisTemplate.boundListOps(key)
                .range(start, stop);
    }

    /**
     * 获取列表指定索引的元素
     *
     * @param key   Key 名称
     * @param index 索引
     * @return 元素值
     */
    public String lindex(String key, long index) {
        return stringRedisTemplate.boundListOps(key)
                .index(index);
    }

    /**
     * 设置列表指定索引的元素值
     *
     * @param key   Key 名称
     * @param index 索引
     * @param value 元素值
     * @return OK
     */
    public String lset(String key, long index, String value) {
        stringRedisTemplate.boundListOps(key)
                .set(index, value);
        return OK;
    }

    /**
     * 给hash key 增加指定的值
     *
     * @param key    Key 名称
     * @param field  hash-key
     * @param amount 定的值
     * @return 最新的值
     */
    public Long hincrby(String key, String field, long amount) {
        return stringRedisTemplate.boundHashOps(key)
                .increment(field, amount);
    }

    /**
     * 给hash key 增加1
     *
     * @param key   Key 名称
     * @param field hash-key
     * @return 最新的值
     */
    public Long hincrbyOne(String key, String field) {
        return hincrby(key, field, 1L);
    }

    /**
     * 获取hash中指定key的value
     *
     * @param key   Key 名称
     * @param field hash-key
     * @return
     */
    public String hget(String key, String field) {
        Object value = stringRedisTemplate.boundHashOps(key)
                .get(field);
        return value == null ? null : value.toString();
    }

    /**
     * 给hash设置指定的key和value
     *
     * @param key   Key 名称
     * @param field hash-key
     * @param value 值
     * @return TRUE
     */
    public Boolean hset(String key, String field, String value) {
        stringRedisTemplate.boundHashOps(key)
                .put(field, value);
        return Boolean.TRUE;
    }

    /**
     * 查看哈希表 key 中，给定域 field 是否存在。
     *
     * @param key   hash表的名称
     * @param field hash的filed
     * @return hash表中全部键值对
     */
    public Boolean hexists(String key, String field) {
        return stringRedisTemplate.boundHashOps(key)
                .hasKey(field);
    }

    /**
     * 获取hash中所有的key和value
     *
     * @param key Key 名称
     * @return 所有的key和value
     */
    public Map<String, String> hgetall(String key) {
        Map<Object, Object> entries = stringRedisTemplate.boundHashOps(key)
                .entries();
        if (entries == null) {
            return Map.of();
        }

        Map<String, String> result = new LinkedHashMap<>(entries.size());
        entries.forEach((k, v) -> {
            result.put(Objects.toString(k), Objects.toString(v));
        });
        return result;
    }

    /**
     * 批量插入
     * @param key 名称
     * @param value 值
     */
    public Boolean hputall (final String key , final Map<String, String> value) {
        this.stringRedisTemplate.boundHashOps(key).putAll(value);
        return Boolean.TRUE;
    }

    /**
     * string 自增1
     *
     * @param key Key名称
     * @return 当前的值
     */
    public long incr(String key) {
        return stringRedisTemplate.boundValueOps(key)
                .increment();
    }

    /**
     * string 自增1
     *
     * @param key Key名称
     * @return 当前的值
     */
    public long incrOne(String key) {
        return incr(key);
    }


    /**
     * string 增加指定的值
     *
     * @param key   Key名称
     * @param delta 需要增加的值
     * @return 当前的值
     */
    public long incrBy(String key, long delta) {
        return stringRedisTemplate.boundValueOps(key)
                .increment(delta);
    }

    /**
     * string 自减1
     *
     * @param key Key名称
     * @return 当前的值
     */
    public long decr(String key) {
        return stringRedisTemplate.boundValueOps(key)
                .decrement();
    }

    /**
     * string 自减1
     *
     * @param key Key名称
     * @return 当前的值
     */
    public long decrBy(String key, long delta) {
        return stringRedisTemplate.boundValueOps(key)
                .decrement(delta);
    }

    /**
     * 获取互斥锁 (仅互斥, 不含串行等待功能)
     *
     * @param key 锁的 Key
     * @return 锁对象
     */
    public RLock getDistributedMutexLock(String key) {
        return redissonClient.getLock(key);
    }

    /**
     * 获取自增数对象
     *
     * @param key 自增数的 Key
     * @return 自增数对象
     */
    public RAtomicLong getDistributedAtomicLong(String key) {
        return redissonClient.getAtomicLong(key);
    }


    /**
     * 获取key的value类型
     *
     * @param key 缓存key
     * @return java.lang.String value 类型，（string,hash,list,set,zset）
     */
    public String type(String key) {
        return stringRedisTemplate.type(key)
                .code();
    }

    /**
     * 添加一个或者多个值到set
     *
     * @param key     缓存key
     * @param members 成员
     * @return java.lang.Long
     */
    public Long sadd(String key, String... members) {
        return stringRedisTemplate.boundSetOps(key)
                .add(members);
    }

    /**
     * 返回集合中的所有成员
     *
     * @param key 缓存key
     * @return 所有成员列表
     */
    public Set<String> smembers(String key) {
        return stringRedisTemplate.boundSetOps(key)
                .members();
    }

    /**
     * Redis Zadd 命令 - 向有序集合添加一个或多个成员，或者更新已存在成员的分数
     *
     * @param key    缓存key
     * @param score  分数
     * @param member 成员
     * @return java.lang.Long
     */
    public Long zadd(String key, double score, String member) {
        Boolean result = stringRedisTemplate.boundZSetOps(key)
                .add(member, score);
        return Boolean.TRUE.equals(result) ? 1L : 0L;
    }

    /**
     * Redis Zrange 命令 - 通过索引区间返回有序集合成指定区间内的成员
     *
     * @param key   缓存key
     * @param start 开始范围
     * @param stop  结束范围
     * @return 指定区间内的成员列表
     */
    public List<String> zrange(String key, long start, long stop) {
        Set<String> range = stringRedisTemplate.boundZSetOps(key)
                .range(start, stop);
        return range == null ? List.of() : new ArrayList<>(range);
    }

    /**
     * 重命名key
     *
     * @param key    原key
     * @param newKey 新key
     * @return java.lang.String
     */
    public String rename(String key, String newKey) {
        stringRedisTemplate.rename(key, newKey);
        return OK;
    }

    /**
     * 获取zset区间值，返回包含score
     *
     * @param key   缓存key
     * @param start 开始范围
     * @param stop  结束范围
     * @return 指定区间值的所有成员和分值
     */
    public List<KV<String, Double>> zrevrangeWithScores(String key, long start, long stop) {
        Set<ZSetOperations.TypedTuple<String>> withScores = stringRedisTemplate.boundZSetOps(key)
                .reverseRangeWithScores(start, stop);
        if (withScores == null) {
            return List.of();
        }

        List<KV<String, Double>> result = new ArrayList<>();
        withScores.forEach(v -> {
            result.add(new KV<>(v.getValue(), v.getScore()));
        });
        return result;
    }

    /**
     * 执行lua脚本
     *
     * @param script 脚本
     * @param keys   key
     * @param args   参数
     * @return 结果
     */
    public String executeScript(String script, List<String> keys, Object... args) {
        return executeScript(String.class,
                script,
                keys,
                args);
    }

    /**
     * 执行lua脚本
     *
     * @param resultType 结果类型
     * @param script     脚本
     * @param keys       key
     * @param args       参数
     * @return 结果
     */
    public <T> T executeScript(Class<T> resultType, String script, List<String> keys, Object... args) {
        return stringRedisTemplate.execute(RedisScript.of(script, resultType),
                keys,
                args);
    }

    @Data
    @AllArgsConstructor
    public static class KV<K, V> {
        private K k;
        private V v;
    }

}
