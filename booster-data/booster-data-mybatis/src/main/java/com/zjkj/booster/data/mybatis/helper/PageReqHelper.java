package com.zjkj.booster.data.mybatis.helper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zjkj.booster.common.protocol.PageReq;

/**
 * @author zhongym
 */
public class PageReqHelper {

    public static <T> Page<T> of(PageReq req) {
        return new Page<>(req.getPageNum(), req.getPageSize());
    }

}
