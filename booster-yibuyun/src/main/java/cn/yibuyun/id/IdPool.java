package cn.yibuyun.id;

import com.zjkj.booster.sequence.id.IdHelper;

/**
 * id池
 *
 * @author itfinally
 * 为了过渡旧有的id-server使用
 * @see IdHelper
 */
@Deprecated
public final class IdPool {
    private IdPool() {
    }

    public static long getId() {
        return IdHelper.getId();
    }

}
