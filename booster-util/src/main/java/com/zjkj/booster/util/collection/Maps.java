package com.zjkj.booster.util.collection;


import com.zjkj.booster.util.tuple.Pair;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * 哈希表工具
 *
 * @author itfinally
 */
public final class Maps {
    private Maps() {
    }

    public static boolean isEmpty(Map<?, ?> map) {
        return Objects.isNull(map) || map.isEmpty();
    }

    public static boolean isNotEmpty(Map<?, ?> map) {
        return Objects.nonNull(map) && !map.isEmpty();
    }

    @SafeVarargs
    public static <K, V> Map<K, V> newHashMap(Pair<K, V>... pairs) {
        Objects.requireNonNull(pairs, "键值对列表不允许为 null");

        return Arrays.stream(pairs).collect(Collectors.toMap(Pair::getVal0, Pair::getVal1));
    }

    @SafeVarargs
    public static <K, V> Map<K, V> newImmutableHashMap(Pair<K, V>... pairs) {
        return Collections.unmodifiableMap(newHashMap(pairs));
    }

    @SafeVarargs
    public static <K, V> ConcurrentMap<K, V> newConcurrentHashMap(Pair<K, V>... pairs) {
        Objects.requireNonNull(pairs, "键值对列表不允许为 null");

        return Arrays.stream(pairs).collect(Collectors.toConcurrentMap(Pair::getVal0, Pair::getVal1));
    }
}
