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
@Deprecated
public class BaseEntity {

    /**
     * 是否删除：0否 1 是
     */
    @TableField(value = "is_deleted", fill = FieldFill.INSERT)
    @Deprecated
    private Integer isDeleted;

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
