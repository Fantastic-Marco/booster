package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.zjkj.booster.json.jackson.modifier.BoosterBeanDeserializerModifier;
import com.zjkj.booster.json.jackson.modifier.BoosterSerializerModifier;

/**
 * @author zhongym
 */
public class BoosterNullValueModule extends SimpleModule {

    private static final long serialVersionUID = 6836907286485519754L;

    public BoosterNullValueModule() {
        super("BoosterNullValueModule");
        // null 值处理
        this.setSerializerModifier(new BoosterSerializerModifier());
        this.setDeserializerModifier(new BoosterBeanDeserializerModifier());
    }
}
