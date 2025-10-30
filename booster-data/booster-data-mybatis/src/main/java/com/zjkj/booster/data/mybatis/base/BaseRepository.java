package com.zjkj.booster.data.mybatis.base;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.List;

/**
 * @author qinkangdeid
 * @since 2020/9/8
 */
public abstract class BaseRepository<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> {

    /**
     * 根据某列获取一条记录
     *
     * @param column 列名
     * @param val    列值
     * @return T实体
     */
    public T getOneByColumn(SFunction<T, ?> column, Object val) {
        LambdaQueryWrapper<T> query = new LambdaQueryWrapper<>();
        query.eq(column, val);
        return super.getOne(query);
    }

    /**
     * 根据某列获取一条记录
     *
     * @param column 列名
     * @param val    列值
     * @return T实体
     */
    public T getFirstByColumn(SFunction<T, ?> column, Object val) {
        LambdaQueryWrapper<T> query = new LambdaQueryWrapper<>();
        query.eq(column, val);
        query.last("limit 1");
        return getFirst(list(query));
    }

    /**
     * 获取第一个
     *
     * @param records 记录
     * @return {@link T}
     */
    public <T> T getFirst(List<T> records) {
        if (CollectionUtils.isEmpty(records)) {
            return null;
        }
        return records.get(0);
    }

    /**
     * 逻辑删除,带更新人
     *
     * @return 是否成功
     */
    public boolean logicDelete(Serializable id) {
        return removeById(id, true);
    }

}
