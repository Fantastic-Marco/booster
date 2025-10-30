package com.zjkj.booster.common.protocol;

import com.zjkj.booster.common.annotation.JsonNumberFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;

/**
 * 分页基础响应实体
 *
 * @author itfinally
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PageRespVo<T> implements Serializable {

    /**
     * 当前页码, 主要给 web 端做分页校验
     */
    @Builder.Default
    @JsonNumberFormat(style = JsonNumberFormat.Style.NUMBER)
    private int page = 0;

    /**
     * 总数据量
     */
    @Builder.Default
    @JsonNumberFormat(style = JsonNumberFormat.Style.NUMBER)
    private long total = 0L;

    /**
     * 分页数据
     */
    @Builder.Default
    private Collection<T> list = new ArrayList<>();
}
