package com.zjkj.booster.util.collection;


import com.zjkj.booster.common.exception.Exceptions;
import com.zjkj.booster.common.function.ThrowableFunction;
import com.zjkj.booster.util.tuple.Pair;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;



/**
 * 流处理 API
 *
 * @author itfinally
 */
public final class Streams {

    private Streams() {
    }

    /**
     * 仅为简化 stream 操作的 API, operateAsList 与 operateAsSet 两个函数均为该函数的辅助方法
     *
     * @param dataSource 数据源
     * @param factory    最终收集数据的集合提供者
     * @param handler    数据源处理器
     * @param <T>        输入数据类型
     * @param <R>        输出数据类型
     * @param <C>        输出数据集合类型
     * @return 数据集合
     */
    public static <T, R, C extends Collection<R>> C operate(
            Stream<T> dataSource, Supplier<C> factory, Function<Stream<T>, Stream<R>> handler) {

        Objects.requireNonNull(dataSource, "数据源不允许为 null");

        return handler.apply(dataSource).collect(Collectors.toCollection(factory));
    }

    /**
     * 与 {@link #operate(Stream, Supplier, Function)} 方法的文档一致
     *
     * @return 处理数据流后以列表的形式返回
     */
    public static <T, R> List<R> operateAsList(Stream<T> dataSource, Function<Stream<T>, Stream<R>> handler) {
        Objects.requireNonNull(dataSource, "数据源不允许为 null");
        Objects.requireNonNull(handler, "处理器不允许为 null");

        return operate(dataSource, () -> new ArrayList<>(16), handler);
    }

    /**
     * 与 {@link #operate(Stream, Supplier, Function)} 方法的文档一致
     *
     * @return 处理数据流后以集合的形式返回
     */
    public static <T, R> Set<R> operateAsSet(Stream<T> dataSource, Function<Stream<T>, Stream<R>> handler) {
        Objects.requireNonNull(dataSource, "数据源不允许为 null");
        Objects.requireNonNull(handler, "处理器不允许为 null");

        return operate(dataSource, () -> new HashSet<>(16), handler);
    }

    /**
     * 将多个数据流合并为一个数据流
     *
     * @param streams 数据流列表
     * @param <T>     数据类型
     * @return 合并后的数据流
     */
    @SafeVarargs
    public static <T> Stream<T> concat(Stream<T>... streams) {
        Objects.requireNonNull(streams, "数据流列表不允许为 null");

        Stream<T> mergingStream = Stream.empty();

        for (Stream<T> stream : streams) {
            mergingStream = Stream.concat(mergingStream, stream);
        }

        return mergingStream;
    }

    /**
     * 为两组列表创建并行迭代的数据流, 注意获取数据流后请立即消费, 最好在当前函数栈内立即消费.
     * <p>
     * 请勿泄漏该方法返回的数据流, 否则存在内存泄漏的风险.
     *
     * @param source1 列表之一
     * @param source2 列表之一
     * @param <A>     c1 列表的元素类型
     * @param <B>     c2 列表的元素类型
     * @return 并行迭代两组列表的数据流
     */
    public static <A, B> Stream<Pair<A, B>> zip(Collection<A> source1, Collection<B> source2) {
        Objects.requireNonNull(source1, "source1 列表不能为 null");
        Objects.requireNonNull(source2, "source2 列表不能为 null");

        List<A> copier1 = Lists.newImmutableArrayList(source1);
        List<B> copier2 = Lists.newImmutableArrayList(source2);

        return IntStream.range(0, Math.min(copier1.size(), copier2.size()))
                .mapToObj(index -> new Pair<>(copier1.get(index), copier2.get(index)));
    }

    /**
     * 按条件合并元素
     *
     * @param conditional 条件回调函数
     * @param <T>         回调函数的参数类型
     * @return predicate 对象
     */
    public static <T> Predicate<T> distinctOnConditional(ThrowableFunction<T, Object> conditional) {
        Objects.requireNonNull(conditional, "过滤条件不允许为 null");

        Set<Object> strainer = Sets.newConcurrentHashSet();

        return it -> {
            try {
                return strainer.add(conditional.apply(it));

            } catch (Throwable e) {
                throw Exceptions.unchecked(e);
            }
        };
    }
}
