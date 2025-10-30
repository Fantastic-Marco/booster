package com.zjkj.booster.logging;

import lombok.experimental.UtilityClass;
import org.slf4j.Logger;
import org.slf4j.Marker;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/7/19 下午7:27
 */
@UtilityClass
public class AllowedLogger {
    /**
     * Log a message at the TRACE level.
     *
     * @param msg the message string to be logged
     * @since 1.4
     */
    public void trace(final Logger log, final String msg) {
        if (log.isTraceEnabled()) {
            log.trace(msg);
        }
    }

    /**
     * Log a message at the TRACE level according to the specified format
     * and argument.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the TRACE level. </p>
     *
     * @param format the format string
     * @param arg    the argument
     * @since 1.4
     */
    public void trace(final Logger log, final String format, final Object arg) {
        if (log.isTraceEnabled()) {
            log.trace(format, arg);
        }
    }

    /**
     * Log a message at the TRACE level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the TRACE level. </p>
     *
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     * @since 1.4
     */
    public void trace(final Logger log, final String format, final Object arg1, final Object arg2) {
        if (log.isTraceEnabled()) {
            log.trace(format, arg1, arg2);
        }
    }

    /**
     * Log a message at the TRACE level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous string concatenation when the logger
     * is disabled for the TRACE level. However, this variant incurs the hidden
     * (and relatively small) cost of creating an <code>Object[]</code> before invoking the method,
     * even if this logger is disabled for TRACE. The variants taking {@link #trace(String, Object) one} and
     * {@link #trace(String, Object, Object) two} arguments exist solely in order to avoid this hidden cost.</p>
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     * @since 1.4
     */
    public void trace(final Logger log, final String format, final Object... arguments) {
        if (log.isTraceEnabled()) {
            log.trace(format, arguments);
        }
    }

    /**
     * Log an exception (throwable) at the TRACE level with an
     * accompanying message.
     *
     * @param msg the message accompanying the exception
     * @param t   the exception (throwable) to log
     * @since 1.4
     */
    public void trace(final Logger log, final String msg, final Throwable t) {
        if (log.isTraceEnabled()) {
            log.trace(msg, t);
        }
    }


    /**
     * Log a message with the specific Marker at the TRACE level.
     *
     * @param marker the marker data specific to this log statement
     * @param msg    the message string to be logged
     * @since 1.4
     */
    public void trace(final Logger log, final Marker marker, final String msg) {
        if (log.isTraceEnabled(marker)) {
            log.trace(marker, msg);
        }
    }

    /**
     * This method is similar to {@link #trace(String, Object)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg    the argument
     * @since 1.4
     */
    public void trace(final Logger log, final Marker marker, final String format, final Object arg) {
        if (log.isTraceEnabled(marker)) {
            log.trace(marker, format, arg);
        }
    }

    /**
     * This method is similar to {@link #trace(String, Object, Object)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     * @since 1.4
     */
    public void trace(final Logger log, final Marker marker, final String format, final Object arg1, final Object arg2) {
        if (log.isTraceEnabled(marker)) {
            log.trace(marker, format, arg1, arg2);
        }
    }

    /**
     * This method is similar to {@link #trace(String, Object...)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker   the marker data specific to this log statement
     * @param format   the format string
     * @param argArray an array of arguments
     * @since 1.4
     */
    public void trace(final Logger log, final Marker marker, final String format, final Object... argArray) {
        if (log.isTraceEnabled(marker)) {
            log.trace(marker, format, argArray);
        }
    }

    /**
     * This method is similar to {@link #trace(String, Throwable)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param msg    the message accompanying the exception
     * @param t      the exception (throwable) to log
     * @since 1.4
     */
    public void trace(final Logger log, final Marker marker, final String msg, final Throwable t) {
        if (log.isTraceEnabled(marker)) {
            log.trace(marker, msg, t);
        }
    }


    /**
     * Log a message at the DEBUG level.
     *
     * @param msg the message string to be logged
     */
    public void debug(final Logger log, final String msg) {
        if (log.isDebugEnabled()) {
            log.debug(msg);
        }
    }

    /**
     * Log a message at the DEBUG level according to the specified format
     * and argument.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the DEBUG level. </p>
     *
     * @param format the format string
     * @param arg    the argument
     */
    public void debug(final Logger log, final String format, final Object arg) {
        if (log.isDebugEnabled()) {
            log.debug(format, arg);
        }
    }

    /**
     * Log a message at the DEBUG level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the DEBUG level. </p>
     *
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void debug(final Logger log, final String format, final Object arg1, final Object arg2) {
        if (log.isDebugEnabled()) {
            log.debug(format, format, arg1, arg2);
        }
    }

    /**
     * Log a message at the DEBUG level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous string concatenation when the logger
     * is disabled for the DEBUG level. However, this variant incurs the hidden
     * (and relatively small) cost of creating an <code>Object[]</code> before invoking the method,
     * even if this logger is disabled for DEBUG. The variants taking
     * {@link #debug(String, Object) one} and {@link #debug(String, Object, Object) two}
     * arguments exist solely in order to avoid this hidden cost.</p>
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void debug(final Logger log, final String format, final Object... arguments) {
        if (log.isDebugEnabled()) {
            log.debug(format, format, arguments);
        }
    }

    /**
     * Log an exception (throwable) at the DEBUG level with an
     * accompanying message.
     *
     * @param msg the message accompanying the exception
     * @param t   the exception (throwable) to log
     */
    public void debug(final Logger log, final String msg, final Throwable t) {
        if (log.isDebugEnabled()) {
            log.debug(msg, t);
        }
    }


    /**
     * Log a message with the specific Marker at the DEBUG level.
     *
     * @param marker the marker data specific to this log statement
     * @param msg    the message string to be logged
     */
    public void debug(final Logger log, final Marker marker, final String msg) {
        if (log.isDebugEnabled(marker)) {
            log.debug(marker, msg);
        }
    }

    /**
     * This method is similar to {@link #debug(String, Object)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg    the argument
     */
    public void debug(final Logger log, final Marker marker, final String format, final Object arg) {
        if (log.isDebugEnabled(marker)) {
            log.debug(marker, format, arg);
        }
    }

    /**
     * This method is similar to {@link #debug(String, Object, Object)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void debug(final Logger log, final Marker marker, final String format, final Object arg1, final Object arg2) {
        if (log.isDebugEnabled(marker)) {
            log.debug(marker, format, arg1, arg2);
        }
    }

    /**
     * This method is similar to {@link #debug(String, Object...)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker    the marker data specific to this log statement
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void debug(final Logger log, final Marker marker, final String format, final Object... arguments) {
        if (log.isDebugEnabled(marker)) {
            log.debug(marker, format, arguments);
        }
    }

    /**
     * This method is similar to {@link #debug(String, Throwable)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param msg    the message accompanying the exception
     * @param t      the exception (throwable) to log
     */
    public void debug(final Logger log, final Marker marker,final String msg,final Throwable t) {
        if (log.isDebugEnabled(marker)) {
            log.debug(marker, msg, t);
        }
    }


    /**
     * Log a message at the INFO level.
     *
     * @param msg the message string to be logged
     */
    public void info(final Logger log, final String msg) {
        if (log.isInfoEnabled()) {
            log.info(msg);
        }
    }

    /**
     * Log a message at the INFO level according to the specified format
     * and argument.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the INFO level. </p>
     *
     * @param format the format string
     * @param arg    the argument
     */
    public void info(final Logger log,final String format,final Object arg){
        if (log.isInfoEnabled()) {
            log.info(format,arg);
        }
    }

    /**
     * Log a message at the INFO level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the INFO level. </p>
     *
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void info(final Logger log,final String format,final Object arg1,final Object arg2) {
        if (log.isInfoEnabled()) {
            log.info(format,arg1,arg2);
        }
    }

    /**
     * Log a message at the INFO level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous string concatenation when the logger
     * is disabled for the INFO level. However, this variant incurs the hidden
     * (and relatively small) cost of creating an <code>Object[]</code> before invoking the method,
     * even if this logger is disabled for INFO. The variants taking
     * {@link #info(String, Object) one} and {@link #info(String, Object, Object) two}
     * arguments exist solely in order to avoid this hidden cost.</p>
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void info(final Logger log,final String format,final Object... arguments){
        if (log.isInfoEnabled()) {
            log.info(format,arguments);
        }
    }

    /**
     * Log an exception (throwable) at the INFO level with an
     * accompanying message.
     *
     * @param msg the message accompanying the exception
     * @param t   the exception (throwable) to log
     */
    public void info(final Logger log,final String msg,final Throwable t){
        if (log.isInfoEnabled()) {
            log.info(msg,t);
        }
    }



    /**
     * Log a message with the specific Marker at the INFO level.
     *
     * @param marker The marker specific to this log statement
     * @param msg    the message string to be logged
     */
    public void info(final Logger log,final Marker marker,final String msg){
        if (log.isInfoEnabled(marker)) {
            log.info(marker,msg);
        }
    }

    /**
     * This method is similar to {@link #info(String, Object)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg    the argument
     */
    public void info(final Logger log, final Marker marker,final String format,final Object arg){
        if (log.isInfoEnabled(marker)) {
            log.info(marker,format,arg);
        }
    }

    /**
     * This method is similar to {@link #info(String, Object, Object)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void info(final Logger log, final Marker marker,final String format,final Object arg1,final Object arg2){
        if (log.isInfoEnabled(marker)) {
            log.info(marker,format,arg1,arg2);
        }
    }

    /**
     * This method is similar to {@link #info(String, Object...)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker    the marker data specific to this log statement
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void info(final Logger log, final Marker marker,final String format,final Object... arguments){
        if (log.isInfoEnabled(marker)) {
            log.info(marker,format,arguments);
        }
    }

    /**
     * This method is similar to {@link #info(String, Throwable)} method
     * except that the marker data is also taken into consideration.
     *
     * @param marker the marker data for this log statement
     * @param msg    the message accompanying the exception
     * @param t      the exception (throwable) to log
     */
    public void info(final Logger log, final Marker marker,final String msg,final Throwable t){
        if (log.isInfoEnabled(marker)) {
            log.info(marker,msg,t);
        }
    }



    /**
     * Log a message at the WARN level.
     *
     * @param msg the message string to be logged
     */
    public void warn(final Logger log, final String msg){
        if (log.isWarnEnabled()) {
            log.warn(msg);
        }
    }

    /**
     * Log a message at the WARN level according to the specified format
     * and argument.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the WARN level. </p>
     *
     * @param format the format string
     * @param arg    the argument
     */
    public void warn(final Logger log, final String format,final Object arg){
        if (log.isWarnEnabled()) {
            log.warn(format , arg);
        }
    }

    /**
     * Log a message at the WARN level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous string concatenation when the logger
     * is disabled for the WARN level. However, this variant incurs the hidden
     * (and relatively small) cost of creating an <code>Object[]</code> before invoking the method,
     * even if this logger is disabled for WARN. The variants taking
     * {@link #warn(String, Object) one} and {@link #warn(String, Object, Object) two}
     * arguments exist solely in order to avoid this hidden cost.</p>
     *
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void warn(final Logger log, final String format,final Object... arguments){
        if (log.isWarnEnabled()) {
            log.warn(format , arguments);
        }
    }

    /**
     * Log a message at the WARN level according to the specified format
     * and arguments.
     * <p/>
     * <p>This form avoids superfluous object creation when the logger
     * is disabled for the WARN level. </p>
     *
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void warn(final Logger log, final String format,final Object arg1,final Object arg2){
        if (log.isWarnEnabled()) {
            log.warn(format , arg1,arg2);
        }
    }

    /**
     * Log an exception (throwable) at the WARN level with an
     * accompanying message.
     *
     * @param msg the message accompanying the exception
     * @param t   the exception (throwable) to log
     */
    public void warn(final Logger log, final String msg,final Throwable t){
        if (log.isWarnEnabled()) {
            log.warn(msg , t);
        }
    }


    /**
     * Log a message with the specific Marker at the WARN level.
     *
     * @param marker The marker specific to this log statement
     * @param msg    the message string to be logged
     */
    public void warn(final Logger log, final Marker marker,final String msg){
        if (log.isWarnEnabled(marker)) {
            log.warn(marker , msg);
        }
    }

    /**
     * This method is similar to {@link #warn(String, Object)} method except that the
     * marker data is also taken into consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg    the argument
     */
    public void warn(final Logger log, final Marker marker,final String format,final Object arg){
        if (log.isWarnEnabled(marker)) {
            log.warn(marker , format , arg);
        }
    }

    /**
     * This method is similar to {@link #warn(String, Object, Object)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker the marker data specific to this log statement
     * @param format the format string
     * @param arg1   the first argument
     * @param arg2   the second argument
     */
    public void warn(final Logger log, final Marker marker,final String format,final Object arg1,final Object arg2){
        if (log.isWarnEnabled(marker)) {
            log.warn(marker , format , arg1,arg2);
        }
    }

    /**
     * This method is similar to {@link #warn(String, Object...)}
     * method except that the marker data is also taken into
     * consideration.
     *
     * @param marker    the marker data specific to this log statement
     * @param format    the format string
     * @param arguments a list of 3 or more arguments
     */
    public void warn(final Logger log, final Marker marker, String format, Object... arguments){
        if (log.isWarnEnabled(marker)) {
            log.warn(marker , format , arguments);
        }
    }

    /**
     * This method is similar to {@link #warn(String, Throwable)} method
     * except that the marker data is also taken into consideration.
     *
     * @param marker the marker data for this log statement
     * @param msg    the message accompanying the exception
     * @param t      the exception (throwable) to log
     */
    public void warn(final Logger log, final Marker marker, String msg, Throwable t){
        if (log.isWarnEnabled(marker)) {
            log.warn(marker , msg , t);
        }
    }

}
