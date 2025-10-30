package com.zjkj.booster.sequence.id;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import me.ahoo.cosid.IdGenerator;

/**
 * cosid ID生成器
 * 将cosid雪花ID生成器适配到MP主键插入策略接口
 *
 * @author qinkangdeid
 * @date 2022/06/08
 */
public class CosidIdentifierGenerator implements IdentifierGenerator {

    private final IdGenerator idGenerator;

    public CosidIdentifierGenerator(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    /**
     * 获取id
     *
     * @param entity 实体
     * @return {@link Long}
     */
    public Long nextId(Object entity) {
        return idGenerator.generate();
    }


}
