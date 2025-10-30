package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.zjkj.booster.json.jackson.modifier.BoosterBeanDeserializerModifier;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/7 下午5:29
 */
public class BoosterNullValueDeserializerModule  extends SimpleModule {
    private static final long serialVersionUID = 5152667684594518832L;

    public BoosterNullValueDeserializerModule() {
        super("BoosterNullValueDeserializerModule");
        // null 值处理
        this.setDeserializerModifier(new BoosterBeanDeserializerModifier());
    }
}
