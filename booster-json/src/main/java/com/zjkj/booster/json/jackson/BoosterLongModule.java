package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.zjkj.booster.json.jackson.ser.BoosterToStringSerializer;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/8 下午2:34
 */
public class BoosterLongModule extends SimpleModule {
    private static final long serialVersionUID = 8480369023758949538L;

    /**
     * Constructors that should only be used for non-reusable
     * convenience modules used by app code: "real" modules should
     * use actual name and version number information.
     */
    public BoosterLongModule() {
        super("BoosterLongModule");
        //======================= Long类型序列化成string ===========================
        this.addSerializer(Long.class, BoosterToStringSerializer.instance);
        this.addSerializer(long.class, BoosterToStringSerializer.instance);
    }
}
