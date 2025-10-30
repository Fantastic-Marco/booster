package com.zjkj.booster.message.store;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zjkj.booster.message.store.entity.MessageRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * mq消息日志数据库访问层
 *
 * @author zhongym
 * @since 2021-05-24 14:14:10
 */
@Mapper
public interface MessageRecordMapper extends BaseMapper<MessageRecord> {

    @Update("<script> " +
            "UPDATE message_record l\n" +
            "        SET l.state = #{e.state}\n" +
            "        , l.retry = l.retry + 1\n" +
            "        <if test=\"e.finishTime!=null\">\n" +
            "            ,l.finish_time = #{e.finishTime}\n" +
            "        </if>\n" +
            "        <if test=\"e.revisedTime!=null\">\n" +
            "            ,l.revised_time = #{e.revisedTime}\n" +
            "        </if>\n" +
            "        <if test=\"e.remark!=null\">\n" +
            "            ,l.remark = #{e.remark}\n" +
            "        </if>\n" +
            "        WHERE l.message_id = #{e.messageId}" +
            "</script>")
    int updateSate(@Param("e") MessageRecord e);
}