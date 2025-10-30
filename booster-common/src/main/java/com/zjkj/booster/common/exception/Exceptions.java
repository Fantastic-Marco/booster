package com.zjkj.booster.common.exception;


import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Objects;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/**
 * 异常处理相关的 API
 *
 * @author itfinally
 */
public final class Exceptions {

    /**
     * 处理包装异常, 将外装剥离并获取原始异常
     *
     * @param throwable 异常类
     * @return 解包后的异常类
     */
    public static Throwable unwrap(Throwable throwable) {
        if (throwable instanceof UncheckedException
                || throwable instanceof ExecutionException
                || throwable instanceof InvocationTargetException
                || throwable instanceof UndeclaredThrowableException
                || throwable instanceof CompletionException) {

            return throwable.getCause();
        }

        return throwable;
    }

    /**
     * 处理受检异常, 将其变为非受检异常
     *
     * @param throwable 异常类
     * @return 包装后的异常类
     */
    public static RuntimeException unchecked(Throwable throwable) {
        if (throwable instanceof RuntimeException) {
            return (RuntimeException) throwable;
        }

        return new UncheckedException(throwable);
    }

    public static RuntimeException unwrapAndUnchecked(final Throwable throwable) {
        return unchecked(unwrap(throwable));
    }

    public static Throwable getThrowable(final Throwable ex) {
        return getThrowable(ex, false);
    }

    public static Throwable getThrowable(Throwable ex, boolean forceGetCause) {
        while (ex != null) {
            if (ex instanceof InvocationTargetException && ((InvocationTargetException) ex).getTargetException() != null) {
                ex = ((InvocationTargetException) ex).getTargetException();
                continue;
            }
            if (ex instanceof BusinessException) {
                if (Objects.nonNull(ex.getCause()) && forceGetCause) {
                    ex = ex.getCause();
                    continue;
                }
                break;
            }
            if (Objects.nonNull(ex.getCause())) {
                ex = ex.getCause();
                continue;
            }
            break;
        }
        return ex;
    }

    public static BusinessException toBusinessException(final Throwable ex, final String message) {
        return new BusinessException(message, ex);
    }

    public static BusinessException toBusinessException(final Throwable ex) {
        return new BusinessException(ex);
    }

    public static RuntimeException toRuntimeException(Throwable ex) {
        for (; ; ) {
            if (ex instanceof RuntimeException)
                return (RuntimeException) ex;
            if (ex instanceof InvocationTargetException && ((InvocationTargetException) ex).getTargetException() != null) {
                ex = ((InvocationTargetException) ex).getTargetException();
                continue;
            }
            if (Objects.nonNull(ex.getCause())) {
                ex = ex.getCause();
                continue;
            }
            return new RuntimeException(ex);
        }
    }

    public static String traceToString(final Throwable ex) {
        return traceToString(null, ex);
    }

    public static String traceToString(final Object message, final Throwable ex) {
        final var w = new StringWriter();
        try (final var out = new PrintWriter(w)) {
            if (Objects.nonNull(message)) {
                out.println(message);
            }
            if (Objects.nonNull(ex)) {
                ex.printStackTrace(out);
            }
        }
        return w.toString();
    }

    public static void appendTrace(final Appendable out, final Throwable ex) {
        if (out instanceof PrintStream) {
            ex.printStackTrace((PrintStream) out);
        } else if (out instanceof PrintWriter) {
            ex.printStackTrace((PrintWriter) out);
        } else {
            try {
                out.append(traceToString(null, ex));
            } catch (IOException x) {
                //
            }
        }
    }

    public static ClassCastException newClassCastException(final Class<?> fromCls, final Class<?> klass) {
        return new ClassCastException(fromCls.getName() + " cannot be cast to " + klass.getName());
    }

    public static BusinessException newBusinessException(final Throwable ex, final String format, final Object... args) {
        return Objects.nonNull(ex) ? new BusinessException(String.format(format, args), ex) : newBusinessException(String.format(format, args));
    }

    public static BusinessException newBusinessException(final String format, final Object... args) {
        return new BusinessException(String.format(format, args));
    }

    public static <T extends BusinessException> T newBusinessException(final Class<T> klass, final Throwable ex, final String format, final Object... args) {
        try {
            return Objects.nonNull(ex) ? klass.getDeclaredConstructor(String.class, Throwable.class).newInstance(String.format(format, args), ex)
                    : newBusinessException(klass, format, args);
        } catch (Exception e) {
            return null;
        }
    }

    public static <T extends BusinessException> T newBusinessException(final Class<T> klass, final String format, final Object... args) {
        try {
            return klass.getDeclaredConstructor(String.class).newInstance(String.format(format, args));
        } catch (Exception e) {
            return null;
        }
    }

    public static void printStackTrace(final Throwable ex, final PrintStream out, final String msgDesc) {
        printStackTrace(ex, out, msgDesc, true);
    }

    public static void printStackTrace(Throwable ex, PrintStream out, String msgDesc, boolean trace) {
        String msg = ex.getMessage();
        if (Objects.isNull(msg)) {
            msg = "" + ex;
        }
        out.println((msgDesc == null ? "" : msgDesc + ":") + msg);
        if (trace) {
            getThrowable(ex).printStackTrace(out);
        }
    }
}
