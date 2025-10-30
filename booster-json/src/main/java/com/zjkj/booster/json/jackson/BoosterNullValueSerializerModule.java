package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.zjkj.booster.json.jackson.modifier.BoosterSerializerModifier;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/7 下午5:29
 */
public class BoosterNullValueSerializerModule  extends SimpleModule {

    private static final long serialVersionUID = -2735440970682465214L;

    public BoosterNullValueSerializerModule() {
        super("BoosterNullValueSerializerModule");
        // null 值处理
        this.setSerializerModifier(new BoosterSerializerModifier());
    }
}
