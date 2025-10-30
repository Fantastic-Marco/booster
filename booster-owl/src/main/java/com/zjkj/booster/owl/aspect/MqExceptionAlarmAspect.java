package com.zjkj.booster.owl.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import com.zjkj.booster.owl.annotation.MqExceptionCatchAlarm;
import com.zjkj.booster.owl.catcher.ExceptionCatcher;
import com.zjkj.booster.owl.domain.MqAlertMessage;
import com.zjkj.booster.owl.exception.MQException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;


/**
 * 服务异常切面
 *
 * @author qinkangdeid
 * @date 2021/12/11
 */
@Slf4j
@AllArgsConstructor
@Aspect
public class MqExceptionAlarmAspect {

    private final CacheCommands commands;
    private final ExceptionCatcher exceptionCatcher;

    /**
     * 切入点配置
     */
    @Pointcut("@annotation(com.zjkj.booster.owl.annotation.MqExceptionCatchAlarm)")
    public void mqExceptionCatchAlarmPointCut() {
    }

    /**
     * 切点方法执行异常调用
     *
     * @param e {@link Exception}
     */
    @AfterThrowing(value = "mqExceptionCatchAlarmPointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint point, Exception e) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        final var an = method.getAnnotation(MqExceptionCatchAlarm.class);
        if (!(e instanceof MQException)) {
            this.report(new AlarmMsg(an.exchange(), an.queue(), an.vhost(), e.getMessage()), an);
        } else {
            MQException mqE = (MQException) e;
            this.report(new AlarmMsg(mqE.getExchange(), mqE.getQueue(), mqE.getVhost(), mqE.getMessage()), an);
        }
    }

    private void report(final AlarmMsg msg, final MqExceptionCatchAlarm an) {
        final String lockKey = msg.generateLockKey();
        if (StrUtil.isBlank(lockKey)) {
            return;
        }
        boolean existBeGet = commands.setIfAbsent(lockKey, "1", (int) an.gapTime(), TimeUnit.SECONDS);
        if (!existBeGet) {
            throw new BusinessException("请不要重复请求");
        }
        this.exceptionCatcher.report(msg.message());
    }


    private static class AlarmMsg {
        /**
         * 队列名称
         */
        private final String exchange;
        /**
         * 队列名称
         */
        private final String queue;

        /**
         * vhost
         */
        private final String vhost;
        /**
         * 消息
         */
        private final String errMessage;

        public AlarmMsg(final String exchange, final String queue, final String vhost, final String errMessage) {
            this.exchange = exchange;
            this.queue = queue;
            this.vhost = vhost;
            this.errMessage = errMessage;
        }

        public MqAlertMessage message() {
            return new MqAlertMessage(exchange, queue, vhost, errMessage);
        }

        public String generateLockKey() {
            var k = "";
            if (StrUtil.isNotBlank(exchange)) {
                k = this.exchange;
            }
            if (StrUtil.isNotBlank(queue)) {
                k = StrUtil.isBlank(k) ? queue : k.concat(":").concat(queue);
            }
            if (StrUtil.isNotBlank(this.vhost)) {
                k = StrUtil.isBlank(k) ? vhost : k.concat(":").concat(vhost);
            }
            if (StrUtil.isBlank(k)) {
                return k;
            }
            return "FRAMEWORK:MQ_REPEAT_ALARM:" + DigestUtil.md5Hex(k.getBytes());
        }
    }
}
