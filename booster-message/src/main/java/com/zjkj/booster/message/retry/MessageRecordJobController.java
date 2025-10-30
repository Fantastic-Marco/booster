package com.zjkj.booster.message.retry;

import com.zjkj.booster.common.protocol.DataResponse;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentBroker;
import com.zjkj.booster.message.dto.MqRecordAddReq;
import com.zjkj.booster.message.dto.MqRetryReq;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhongym
 */
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("/jobs/mq")
public class MessageRecordJobController {
    private final MessageRecordService messageRecordService;

    /**
     * 执行重试
     *
     * @param req 参数
     * @return DataResponse
     */
    @PostMapping("/retry")
    public synchronized DataResponse<Void> retry(@RequestBody MqRetryReq req) {
        messageRecordService.retryReq(req);
        return DataResponse.ok();
    }

    /**
     * 插入一条mq记录
     *
     * @param req 参数
     * @return DataResponse
     */
    @PostMapping("/record/add")
    public DataResponse<Long> recordAdd(@RequestBody @Validated MqRecordAddReq req) {
        Assert.notNull(req.getType(), "类型不能为空：1：生产者、2：消息者");
        Assert.notNull(req.getMqContent(), "消息内容json能为空");
        Assert.hasLength(req.getExchange(), "交换机不能为空");

        return UserContentBroker.applyAs(parseUser(req),
                () -> DataResponse.ok(messageRecordService.recordAdd(req).getMessageId()));
    }

    /**
     * 插入一条mq记录并且马上执行
     *
     * @param req 参数
     * @return DataResponse
     */
    @PostMapping("/add-exec")
    public DataResponse<Long> andAndExec(@RequestBody @Validated MqRecordAddReq req) {
        Assert.notNull(req.getType(), "类型不能为空：1：生产者、2：消息者");
        Assert.notNull(req.getMqContent(), "消息内容json能为空");
        Assert.hasLength(req.getExchange(), "交换机不能为空");

        return UserContentBroker.applyAs(parseUser(req),
                () -> DataResponse.ok(messageRecordService.andAndExec(req)));
    }

    private UserContent parseUser(MqRecordAddReq req) {
        return new UserContent()
                .setCurrentUserId(req.getCreatorId())
                .setCurrentUserName(req.getCreatorName())
                .setTenantId(req.getTenantId())
                .setSystemCode(req.getSystemCode());
    }
}
