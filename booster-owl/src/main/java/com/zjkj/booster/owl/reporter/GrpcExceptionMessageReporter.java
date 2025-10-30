package com.zjkj.booster.owl.reporter;

import com.zjkj.booster.owl.ReportPayload;
import com.zjkj.booster.owl.ReportServiceGrpc;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午5:50
 */
@AllArgsConstructor
@Slf4j
public class GrpcExceptionMessageReporter implements ExceptionMessageReporter {
    private final ReportServiceGrpc.ReportServiceBlockingStub serviceBlockingStub;

    /**
     * Performs this operation on the given argument.
     *
     * @param payload the input argument
     */
    @Override
    public void accept(final ReportPayload payload) {
        try {
            final var resp = this.serviceBlockingStub.report(payload);
            if (log.isDebugEnabled()) {
                log.debug("上报结果CODE\t{},返回信息\t{}", resp.getCode(), resp.getMessage());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
