package com.zjkj.booster.util;

import java.security.SecureRandom;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机 uuid 工具
 * <p>
 * {@link SecureRandom} 会依赖于操作系统, 而 {@link ThreadLocalRandom} 本身仅使用 cas 实现随机数
 * <p>
 * 使用 ThreadLocalRandom 的 UUID，比默认的 UUID 性能更优
 * <p>
 * 该工具移植于 vjkit
 *
 * @author itfinally
 */
public final class Randoms {

    public static UUID uuid() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new UUID(random.nextLong(), random.nextLong());
    }

    public static String fastId() {
        return uuid().toString().replaceAll("-", "");
    }
}
