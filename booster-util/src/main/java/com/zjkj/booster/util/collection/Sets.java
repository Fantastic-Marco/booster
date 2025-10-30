package com.zjkj.booster.util.collection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 哈希集合与集合操作相关的 API
 *
 * @author itfinally
 */
public final class Sets {
    private Sets() {
    }

    @SafeVarargs
    public static <T> Set<T> newHashSet(T... items) {
        Objects.requireNonNull(items, "元素列表不允许为 null");

        return Stream.of(items).collect(Collectors.toSet());
    }

    public static <T> Set<T> newHashSet(Iterable<T> iterable) {
        Objects.requireNonNull(iterable, "迭代器不允许为 null");

        return Collections.newCollection(iterable, () -> new HashSet<>(16));
    }

    @SafeVarargs
    public static <T> Set<T> newImmutableHashSet(T... items) {
        return Collections.unmodifiableSet(newHashSet(items));
    }

    public static <T> Set<T> newImmutableHashSet(Iterable<T> iterable) {
        return Collections.unmodifiableSet(newHashSet(iterable));
    }

    @SafeVarargs
    public static <T> Set<T> newConcurrentHashSet(T... items) {
        Objects.requireNonNull(items, "元素列表不允许为 null");

        return Arrays.stream(items).collect(Collectors.toCollection(() ->
                Collections.newSetFromMap(new ConcurrentHashMap<>(items.length * 2))));
    }

    /**
     * 交集, 集合运算之一.
     * <p>
     * 如集合 A{1,2,3} 与集合 B{2,3,4}, 其交集为 {2,3}
     *
     * @param sources 参与运算的集合列表
     * @param <T>     集合元素类型
     * @return 所有集合的交集
     */
    @SafeVarargs
    public static <T> Set<T> union(Set<T>... sources) {
        Objects.requireNonNull(sources, "集合列表不允许为 null");

        return Arrays.stream(sources)
                .filter(Objects::nonNull)
                .reduce((source, current) -> source.stream()
                        .filter(current::contains)
                        .collect(Collectors.toSet()))

                .orElse(new HashSet<>());
    }

    /**
     * 差集, 集合运算之一.
     * <p>
     * 如集合 A{1,2,3} 与集合 B{2,3,4}, 集合 A 相对于集合 B 的差集为 {4}
     *
     * @param referSet 参照集合
     * @param sources  参与运算的集合列表
     * @param <T>      集合元素类型
     * @return 返回参照集合与各集合列表的差集
     */
    @SafeVarargs
    public static <T> Set<T> difference(Set<T> referSet, Set<T>... sources) {
        Objects.requireNonNull(sources, "参照列表不允许为 null");
        Objects.requireNonNull(sources, "相对列表不允许为 null");

        return Arrays.stream(sources)
                .filter(Objects::nonNull)
                .reduce(new HashSet<>(), (source, current) -> current.stream()
                        .filter(it -> !referSet.contains(it))
                        .collect(Collectors.toCollection(() -> source)));
    }
}
