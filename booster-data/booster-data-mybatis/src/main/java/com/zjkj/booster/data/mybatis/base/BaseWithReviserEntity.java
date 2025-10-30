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
 * 基础字段+修改者字段基础实体
 *
 * @author qinkangdeid
 * @date 2020/10/10 16:04:27
 * @since 2020-09-09 18:27
 * </p>
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Deprecated
public class BaseWithReviserEntity extends BaseEntity {

    /**
     * 修改人id
     */
    @TableField(value = "reviser_id", fill = FieldFill.INSERT_UPDATE)
    private Long reviserId;


    /**
     * 更新时间
     */
    @TableField(value = "revised_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime revisedTime;
}
