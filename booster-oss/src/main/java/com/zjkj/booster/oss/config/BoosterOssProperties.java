package com.zjkj.booster.oss.config;

import com.zjkj.booster.util.collection.Collections;
import lombok.Data;
import org.springframework.beans.factory.InitializingBean;

import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/28 上午10:58
 */
@Data
public class BoosterOssProperties implements InitializingBean {
    /**
     * 多个
     */
    private List<OssProperties> node;

    @Override
    public void afterPropertiesSet() {
        if (Collections.isEmpty(node)) {
            return;
        }
        this.node.forEach(OssProperties::afterPropertiesSet);
    }
}
