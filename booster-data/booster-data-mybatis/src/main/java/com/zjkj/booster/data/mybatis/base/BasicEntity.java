package com.zjkj.booster.data.mybatis.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * <p>
 *
 * @author qinkangdeid
 * @since 2020-09-09 18:27
 * </p>
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BasicEntity {

    /**
     * 是否删除：0否 1 是
     */
    @TableField(value = "deleted", fill = FieldFill.INSERT)
    private Integer deleted;

    /**
     * 创建人id
     */
    @TableField(value = "creator_id", fill = FieldFill.INSERT)
    private Long creatorId;

    /**
     * 创建时间
     */

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;


}
