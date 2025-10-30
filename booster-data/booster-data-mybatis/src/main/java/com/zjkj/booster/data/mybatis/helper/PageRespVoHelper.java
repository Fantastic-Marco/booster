package com.zjkj.booster.data.mybatis.helper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zjkj.booster.common.protocol.PageRespVo;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 分页条件转换器
 * PageRespVo助手
 * <p>
 *
 * @author zhongym
 */
public class PageRespVoHelper {

    public static <T> PageRespVo<T> empty() {
        return new PageRespVo<>(0, 0, Collections.emptyList());
    }

    public static <T> PageRespVo<T> of(int page, long total, List<T> list) {
        return PageRespVo.<T>builder()
                .page(page)
                .total(total)
                .list(list)
                .build();
    }

    public static <T> PageRespVo<T> of(long page, long total, List<T> list) {
        return PageRespVo.<T>builder()
                .page((int) page)
                .total(total)
                .list(list)
                .build();
    }

    public static <T> PageRespVo<T> of(IPage<T> page) {
        return PageRespVo.<T>builder()
                .page((int) page.getCurrent())
                .total(page.getTotal())
                .list(page.getRecords())
                .build();
    }

    public static <T> PageRespVo<T> of(IPage<?> page, List<T> list) {
        return PageRespVo.<T>builder()
                .page((int) page.getCurrent())
                .total(page.getTotal())
                .list(list)
                .build();
    }

    public static <T> PageRespVo<T> of(IPage<?> page, Supplier<List<T>> supplier) {
        return PageRespVo.<T>builder()
                .page((int) page.getCurrent())
                .total(page.getTotal())
                .list(supplier.get())
                .build();
    }

    public static <T, E> PageRespVo<T> of(IPage<E> page, Function<E, T> mapper) {
        return PageRespVo.<T>builder()
                .page((int) page.getCurrent())
                .total(page.getTotal())
                .list(page.getRecords()
                        .stream()
                        .map(mapper)
                        .collect(Collectors.toList()))
                .build();
    }

}
