package com.zjkj.booster.util.tuple;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 二元组, 需要一次返回两个值可以使用该类
 *
 * @author itfinally
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pair<A, B> {
    private A val0;

    private B val1;

    public Pair(A val0) {
        this.val0 = val0;
    }
}
