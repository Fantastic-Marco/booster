package com.zjkj.booster.util.tuple;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 三元组, 需要一次返回三个值可以使用这个类
 *
 * @author itfinally
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Triplet<A, B, C> {
    private A val0;

    private B val1;

    private C val2;

    public Triplet(A val0) {
        this.val0 = val0;
    }

    public Triplet(A val0, B val1) {
        this.val0 = val0;
        this.val1 = val1;
    }
}
