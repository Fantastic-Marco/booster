package com.zjkj.booster.util.transaction;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.function.Supplier;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/10 上午11:55
 */
@UtilityClass
@Slf4j
public class TransactionUtil {

    public <T> void beforeCompletion(final Supplier<T> supplier) {
        try {
            exec(supplier, new TransactionSynchronization() {
                @Override
                public void beforeCompletion() {
                    supplier.get();
                }
            });
        } catch (Exception e) {
            log.error(String.format("事务处理提交前,处理异常:[%s]", e.getMessage()), e);
        }
    }

    public <T> void beforeCommit(final Supplier<T> supplier) {
        try {
            exec(supplier, new TransactionSynchronization() {
                @Override
                public void beforeCommit(boolean readOnly) {
                    supplier.get();
                }
            });
        } catch (Exception e) {
            log.error(String.format("事务处理提交前,处理异常:[%s]", e.getMessage()), e);
        }
    }

    public <T> void afterCommit(final Supplier<T> supplier) {
        try {
            exec(supplier, new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    supplier.get();
                }
            });
        } catch (Exception e) {
            log.error(String.format("事务处理提交后,处理异常:[%s]", e.getMessage()), e);
        }
    }

    public <T> void afterCompletion(final Supplier<T> supplier) {
        try {
            exec(supplier, new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    supplier.get();
                }
            });
        } catch (Exception e) {
            log.error(String.format("事务处理提交后,处理异常:[%s]", e.getMessage()), e);
        }
    }

    private <T> void exec(final Supplier<T> supplier, final TransactionSynchronization event) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(event);
        } else {
            supplier.get();
        }
    }
}
