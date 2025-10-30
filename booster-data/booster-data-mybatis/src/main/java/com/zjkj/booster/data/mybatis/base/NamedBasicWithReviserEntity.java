package com.zjkj.booster.data.mybatis.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/4 下午4:55
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NamedBasicWithReviserEntity extends NamedBasicEntity {
    /**
     * 修改人id
     */
    @TableField(value = "reviser_id", fill = FieldFill.INSERT_UPDATE)
    private Long reviserId;
    /**
     * 修改人名称
     */
    @TableField(value = "reviser_name", fill = FieldFill.INSERT)
    private String reviserName;
    /**
     * 更新时间
     */
    @TableField(value = "revised_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime revisedTime;


}
