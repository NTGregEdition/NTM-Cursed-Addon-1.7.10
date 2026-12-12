package com.ntmcursed.test.headless;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thread-safe error and log collector shared across {@code AppClassLoader} and
 * {@code LaunchClassLoader} during headless client integration tests.
 */
public final class HeadlessTestErrors {

    private static final String APPENDER_NAME = "HeadlessTestErrorsWatcher";
    private static final Object LOCK = new Object();
    private static final List<String> ERRORS = new ArrayList<String>();
    private static WatcherAppender watcherAppender;

    private HeadlessTestErrors() {
    }

    public static void recordGlError(String phase, int errorCode) {
        String entry = "[GL_ERROR] @" + (phase != null ? phase : "<null>")
                + ": " + errorCode + " (0x" + Integer.toHexString(errorCode) + ")";
        synchronized (LOCK) {
            ERRORS.add(entry);
        }
    }

    public static void recordLogError(String source, String message) {
        String entry = "[LOG_ERROR] [" + (source != null && !source.isEmpty() ? source : "root")
                + "] " + (message != null ? message : "");
        synchronized (LOCK) {
            ERRORS.add(entry);
        }
    }

    public static List<String> getAndClearErrors() {
        synchronized (LOCK) {
            List<String> copy = new ArrayList<String>(ERRORS);
            ERRORS.clear();
            return copy;
        }
    }

    public static List<String> snapshotErrors() {
        synchronized (LOCK) {
            return Collections.unmodifiableList(new ArrayList<String>(ERRORS));
        }
    }

    public static void clearErrors() {
        synchronized (LOCK) {
            ERRORS.clear();
        }
    }

    public static boolean hasErrors() {
        synchronized (LOCK) {
            return !ERRORS.isEmpty();
        }
    }

    /**
     * Attaches a Log4j2 {@link AbstractAppender} to the root logger and any non-additive
     * configured loggers (such as {@code net.minecraft} and {@code com.mojang}) idempotently.
     */
    public static synchronized void attachLog4jWatcher() {
        if (watcherAppender == null) {
            watcherAppender = new WatcherAppender();
            watcherAppender.start();
        }

        org.apache.logging.log4j.Logger root = LogManager.getRootLogger();
        if (root instanceof Logger) {
            Logger coreRoot = (Logger) root;
            LoggerContext ctx = coreRoot.getContext();
            Configuration config = ctx.getConfiguration();
            if (!coreRoot.getAppenders().containsKey(APPENDER_NAME)) {
                coreRoot.addAppender(watcherAppender);
            }
            for (LoggerConfig lc : config.getLoggers().values()) {
                if (!lc.isAdditive() && !lc.getAppenders().containsKey(APPENDER_NAME)) {
                    lc.addAppender(watcherAppender, null, null);
                }
            }
            ctx.updateLoggers();
        }
    }

    private static boolean throwableMentions(Throwable t, String needle) {
        Throwable cur = t;
        int depth = 0;
        while (cur != null && depth < 16) {
            String name = cur.getClass().getName();
            String msg = cur.getMessage();
            if (name.contains(needle) || (msg != null && msg.contains(needle))) {
                return true;
            }
            cur = cur.getCause();
            depth++;
        }
        return false;
    }

    private static String formatWithThrowable(String msg, Throwable thrown) {
        if (thrown == null) {
            return msg;
        }
        return msg + " (" + thrown.getClass().getName()
                + (thrown.getMessage() != null ? ": " + thrown.getMessage() : "") + ")";
    }

    private static final class WatcherAppender extends AbstractAppender {

        WatcherAppender() {
            super(APPENDER_NAME, null, null, true);
        }

        @Override
        public void append(LogEvent event) {
            if (event == null) {
                return;
            }
            String loggerName = event.getLoggerName() != null ? event.getLoggerName() : "";
            String msg = event.getMessage() != null ? event.getMessage().getFormattedMessage() : "";
            if (msg == null) {
                msg = "";
            }
            Throwable thrown = event.getThrown();
            Level level = event.getLevel();

            if (msg.contains("Using missing texture")
                    || msg.contains("########## GL ERROR ##########")
                    || msg.contains("MixinApplyError")
                    || msg.contains("MixinTargetAlreadyLoadedException")
                    || throwableMentions(thrown, "MixinApplyError")
                    || throwableMentions(thrown, "MixinTargetAlreadyLoadedException")) {
                recordLogError(loggerName, formatWithThrowable(msg, thrown));
                return;
            }

            if (level != null && level.isAtLeastAsSpecificAs(Level.ERROR)) {
                if ("FML".equals(loggerName) && (
                        msg.startsWith("The binary patch set is missing.")
                        || msg.startsWith("FML appears to be missing any signature data."))) {
                    return;
                }
                boolean isTrackedLogger = "FML".equals(loggerName)
                        || loggerName.startsWith("cpw.mods.fml")
                        || "LaunchWrapper".equals(loggerName)
                        || "mixin".equals(loggerName)
                        || "TEXTURE ERRORS".equals(loggerName)
                        || "ntmcursed".equals(loggerName);
                boolean isUncaughtError = thrown != null
                        && !loggerName.startsWith("com.mojang.authlib")
                        && !loggerName.contains("twitch");
                if (isTrackedLogger || isUncaughtError) {
                    recordLogError(loggerName, formatWithThrowable(msg, thrown));
                }
            }
        }
    }
}
