package com.zjkj.booster.sequence.id;

import me.ahoo.cosid.IdGenerator;
import org.springframework.beans.factory.BeanInitializationException;


/**
 * @author zhongym
 */
public final class IdHelper {
    private static IdGenerator idGenerator;

    private IdHelper() {
    }

    public static long getId() {
        return getIdGenerator().generate();
    }

    private static IdGenerator getIdGenerator() {
        if (idGenerator == null) {
            throw new BeanInitializationException("IdHelper未能正常初始化");
        }
        return idGenerator;
    }

    public static void setSnowflakeId(IdGenerator idGenerator) {
        IdHelper.idGenerator = idGenerator;
    }
}
