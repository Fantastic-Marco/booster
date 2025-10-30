package com.zjkj.booster.util.collection;


import com.zjkj.booster.common.exception.DuplicateException;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 集合工具
 *
 * @author itfinally
 */
@SuppressWarnings("unused")
public final class Collections {

    private Collections() {
    }

    // 自定义方法

    public static boolean isEmpty(Collection<?> collection) {
        return Objects.isNull(collection) || collection.isEmpty();
    }

    public static boolean isNotEmpty(Collection<?> collection) {
        return Objects.nonNull(collection) && !collection.isEmpty();
    }

    /**
     * 比较两组列表的元素是否相同, 不受列表本身的类型限制.
     * <p>
     * 如果元素本身也是列表, 那么元素之间的比较则会连带列表本身的类型一并比较
     *
     * @param source   源列表
     * @param contrast 对照列表
     * @param <T>      列表元素类型
     * @return true 则表示两组列表的元素均一致
     */
    public static <T> boolean equals(Collection<T> source, Collection<T> contrast) {
        Objects.requireNonNull(source, "源列表不能为 null");
        Objects.requireNonNull(contrast, "对照列表不能为 null");

        if (source.size() != contrast.size()) {
            return false;
        }

        List<T> sourceList = Lists.newImmutableArrayList(source);
        List<T> contrastList = Lists.newImmutableArrayList(contrast);

        return IntStream.range(0, source.size())
                .allMatch(index -> Objects.equals(sourceList.get(index), contrastList.get(index)));
    }

    /**
     * 按关键属性分类, 关键属性必须唯一, 否则 stream 会抛出异常
     *
     * @param source     数据源
     * @param classifier 分类回调方法
     * @param <K>        关键属性类型
     * @param <V>        数据类型
     * @return 分类后的数据, key 是关键属性, value 是被分类的数据
     */
    public static <K, V> Map<K, V> groupByUniqueKey(
            Collection<V> source, Function<? super V, ? extends K> classifier) {

        Objects.requireNonNull(source, "数据源不允许为 null");
        Objects.requireNonNull(classifier, "分类回调方法不允许为 null");

        Set<Object> filter = Sets.newHashSet();

        // 重复 key 的检测函数
        Consumer<V> assertUniqueKey = it -> {
            Object key = classifier.apply(it);

            if (!filter.add(key)) {
                throw new DuplicateException("当前集合存在重复的 key '" + key + "'");
            }
        };

        return source.stream().peek(assertUniqueKey).collect(Collectors.toMap(classifier, it -> it));
    }

    /**
     * 按关键属性分类成组, 多个重复元素以列表集结
     *
     * @param source     数据源
     * @param classifier 分类回调方法
     * @param <K>        关键属性类型
     * @param <V>        数据类型
     * @return 分类后的数据, key 是关键属性, value 是被分类成组的数据列表
     */
    public static <K, V> Map<K, List<V>> groupBy(Collection<V> source, Function<? super V, ? extends K> classifier) {
        Objects.requireNonNull(source, "数据源不允许为 null");
        Objects.requireNonNull(classifier, "分类回调方法不允许为 null");

        return source.stream().collect(Collectors.groupingBy(classifier));
    }

    static <T, C extends Collection<T>> C newCollection(Iterable<T> iterable, Supplier<C> consumer) {
        C array = consumer.get();

        for (T t : iterable) {
            array.add(t);
        }

        return array;
    }


    // java.util.Collections 原生方法

    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        java.util.Collections.sort(list);
    }

    public static <T> void sort(List<T> list, Comparator<? super T> c) {
        list.sort(c);
    }

    public static <T> int binarySearch(List<? extends Comparable<? super T>> list, T key) {
        return java.util.Collections.binarySearch(list, key);
    }

    public static <T> int binarySearch(List<? extends T> list, T key, Comparator<? super T> c) {
        return java.util.Collections.binarySearch(list, key, c);
    }

    public static void reverse(List<?> list) {
        java.util.Collections.reverse(list);
    }

    public static void shuffle(List<?> list) {
        java.util.Collections.shuffle(list);
    }

    public static void shuffle(List<?> list, Random rnd) {
        java.util.Collections.shuffle(list, rnd);
    }

    public static void swap(List<?> list, int i, int j) {
        java.util.Collections.swap(list, i, j);
    }

    public static <T> void fill(List<? super T> list, T obj) {
        java.util.Collections.fill(list, obj);
    }

    public static <T> void copy(List<? super T> dest, List<? extends T> src) {
        java.util.Collections.copy(dest, src);
    }

    public static <T extends Comparable<? super T>> T min(Collection<? extends T> coll) {
        return java.util.Collections.min(coll);
    }

    public static <T> T min(Collection<? extends T> coll, Comparator<? super T> comp) {
        return java.util.Collections.min(coll, comp);
    }

    public static <T extends Comparable<? super T>> T max(Collection<? extends T> coll) {
        return java.util.Collections.max(coll);
    }

    public static <T> T max(Collection<? extends T> coll, Comparator<? super T> comp) {
        return java.util.Collections.max(coll, comp);
    }

    public static void rotate(List<?> list, int distance) {
        java.util.Collections.rotate(list, distance);
    }

    public static <T> boolean replaceAll(List<T> list, T oldVal, T newVal) {
        return java.util.Collections.replaceAll(list, oldVal, newVal);
    }

    public static int indexOfSubList(List<?> source, List<?> target) {
        return java.util.Collections.indexOfSubList(source, target);
    }

    public static int lastIndexOfSubList(List<?> source, List<?> target) {
        return java.util.Collections.lastIndexOfSubList(source, target);
    }

    public static <T> Collection<T> unmodifiableCollection(Collection<? extends T> c) {
        return java.util.Collections.unmodifiableCollection(c);
    }

    public static <T> Set<T> unmodifiableSet(Set<? extends T> s) {
        return java.util.Collections.unmodifiableSet(s);
    }

    public static <T> SortedSet<T> unmodifiableSortedSet(SortedSet<T> s) {
        return java.util.Collections.unmodifiableSortedSet(s);
    }

    public static <T> NavigableSet<T> unmodifiableNavigableSet(NavigableSet<T> s) {
        return java.util.Collections.unmodifiableNavigableSet(s);
    }

    public static <T> List<T> unmodifiableList(List<? extends T> list) {
        return java.util.Collections.unmodifiableList(list);
    }

    public static <K, V> Map<K, V> unmodifiableMap(Map<? extends K, ? extends V> m) {
        return java.util.Collections.unmodifiableMap(m);
    }

    public static <K, V> SortedMap<K, V> unmodifiableSortedMap(SortedMap<K, ? extends V> m) {
        return java.util.Collections.unmodifiableSortedMap(m);
    }

    public static <K, V> NavigableMap<K, V> unmodifiableNavigableMap(NavigableMap<K, ? extends V> m) {
        return java.util.Collections.unmodifiableNavigableMap(m);
    }

    public static <T> Collection<T> synchronizedCollection(Collection<T> c) {
        return java.util.Collections.synchronizedCollection(c);
    }

    public static <T> Set<T> synchronizedSet(Set<T> s) {
        return java.util.Collections.synchronizedSet(s);
    }

    public static <T> SortedSet<T> synchronizedSortedSet(SortedSet<T> s) {
        return java.util.Collections.synchronizedSortedSet(s);
    }

    public static <T> NavigableSet<T> synchronizedNavigableSet(NavigableSet<T> s) {
        return java.util.Collections.synchronizedNavigableSet(s);
    }

    public static <T> List<T> synchronizedList(List<T> list) {
        return java.util.Collections.synchronizedList(list);
    }

    public static <K, V> Map<K, V> synchronizedMap(Map<K, V> m) {
        return java.util.Collections.synchronizedMap(m);
    }

    public static <K, V> SortedMap<K, V> synchronizedSortedMap(SortedMap<K, V> m) {
        return java.util.Collections.synchronizedSortedMap(m);
    }

    public static <K, V> NavigableMap<K, V> synchronizedNavigableMap(NavigableMap<K, V> m) {
        return java.util.Collections.synchronizedNavigableMap(m);
    }

    public static <E> Collection<E> checkedCollection(Collection<E> c, Class<E> type) {
        return java.util.Collections.checkedCollection(c, type);
    }

    public static <E> Queue<E> checkedQueue(Queue<E> queue, Class<E> type) {
        return java.util.Collections.checkedQueue(queue, type);
    }

    public static <E> Set<E> checkedSet(Set<E> s, Class<E> type) {
        return java.util.Collections.checkedSet(s, type);
    }

    public static <E> SortedSet<E> checkedSortedSet(SortedSet<E> s, Class<E> type) {
        return java.util.Collections.checkedSortedSet(s, type);
    }

    public static <E> NavigableSet<E> checkedNavigableSet(NavigableSet<E> s, Class<E> type) {
        return java.util.Collections.checkedNavigableSet(s, type);
    }

    public static <E> List<E> checkedList(List<E> list, Class<E> type) {
        return java.util.Collections.checkedList(list, type);
    }

    public static <K, V> Map<K, V> checkedMap(Map<K, V> m, Class<K> keyType, Class<V> valueType) {
        return java.util.Collections.checkedMap(m, keyType, valueType);
    }

    public static <K, V> SortedMap<K, V> checkedSortedMap(SortedMap<K, V> m, Class<K> keyType, Class<V> valueType) {
        return java.util.Collections.checkedSortedMap(m, keyType, valueType);
    }

    public static <K, V> NavigableMap<K, V> checkedNavigableMap(NavigableMap<K, V> m, Class<K> keyType, Class<V> valueType) {
        return java.util.Collections.checkedNavigableMap(m, keyType, valueType);
    }

    public static <T> Iterator<T> emptyIterator() {
        return java.util.Collections.emptyIterator();
    }

    public static <T> ListIterator<T> emptyListIterator() {
        return java.util.Collections.emptyListIterator();
    }

    public static <T> Enumeration<T> emptyEnumeration() {
        return java.util.Collections.emptyEnumeration();
    }

    public static <T> Set<T> emptySet() {
        return java.util.Collections.emptySet();
    }

    public static <E> SortedSet<E> emptySortedSet() {
        return java.util.Collections.emptySortedSet();
    }

    public static <E> NavigableSet<E> emptyNavigableSet() {
        return java.util.Collections.emptyNavigableSet();
    }

    public static <T> List<T> emptyList() {
        return java.util.Collections.emptyList();
    }

    public static <K, V> Map<K, V> emptyMap() {
        return java.util.Collections.emptyMap();
    }

    public static <K, V> SortedMap<K, V> emptySortedMap() {
        return java.util.Collections.emptySortedMap();
    }

    public static <K, V> NavigableMap<K, V> emptyNavigableMap() {
        return java.util.Collections.emptyNavigableMap();
    }

    public static <T> Set<T> singleton(T o) {
        return java.util.Collections.singleton(o);
    }

    public static <T> List<T> singletonList(T o) {
        return java.util.Collections.singletonList(o);
    }

    public static <K, V> Map<K, V> singletonMap(K key, V value) {
        return java.util.Collections.singletonMap(key, value);
    }

    public static <T> List<T> nCopies(int n, T o) {
        return java.util.Collections.nCopies(n, o);
    }

    public static <T> Comparator<T> reverseOrder() {
        return java.util.Collections.reverseOrder();
    }

    public static <T> Comparator<T> reverseOrder(Comparator<T> cmp) {
        return java.util.Collections.reverseOrder(cmp);
    }

    public static <T> Enumeration<T> enumeration(Collection<T> c) {
        return java.util.Collections.enumeration(c);
    }

    public static <T> ArrayList<T> list(Enumeration<T> e) {
        return java.util.Collections.list(e);
    }

    public static int frequency(Collection<?> c, Object o) {
        return java.util.Collections.frequency(c, o);
    }

    public static boolean disjoint(Collection<?> c1, Collection<?> c2) {
        return java.util.Collections.disjoint(c1, c2);
    }

    @SafeVarargs
    public static <T> boolean addAll(Collection<? super T> c, T... elements) {
        return java.util.Collections.addAll(c, elements);
    }

    public static <E> Set<E> newSetFromMap(Map<E, Boolean> map) {
        return java.util.Collections.newSetFromMap(map);
    }

    public static <T> Queue<T> asLifoQueue(Deque<T> deque) {
        return java.util.Collections.asLifoQueue(deque);
    }



    /**
     * 新建一个ArrayList
     *
     * @param <T>        集合元素类型
     * @param collection 集合
     * @return ArrayList对象
     */
    public static <T> ArrayList<T> newArrayList(Collection<T> collection) {
        return Lists.toList(collection);
    }

    /**
     * 新建一个ArrayList<br>
     * 提供的参数为null时返回空{@link ArrayList}
     *
     * @param <T>      集合元素类型
     * @param iterable {@link Iterable}
     * @return ArrayList对象
     * @since 3.1.0
     */
    public static <T> ArrayList<T> newArrayList(Iterable<T> iterable) {
        return Lists.toList(iterable);
    }

    /**
     * 新建一个ArrayList<br>
     * 提供的参数为null时返回空{@link ArrayList}
     *
     * @param <T>      集合元素类型
     * @param iterator {@link Iterator}
     * @return ArrayList对象
     * @since 3.0.8
     */
    public static <T> ArrayList<T> newArrayList(Iterator<T> iterator) {
        return Lists.toList(iterator);
    }

    /**
     * 新建一个ArrayList<br>
     * 提供的参数为null时返回空{@link ArrayList}
     *
     * @param <T>         集合元素类型
     * @param enumeration {@link Enumeration}
     * @return ArrayList对象
     * @since 3.0.8
     */
    public static <T> ArrayList<T> newArrayList(Enumeration<T> enumeration) {
        return Lists.toList(enumeration);
    }

}
