package dev.xcrafttm.xcvelocitytools.feature;

import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.spi.LoggerContextFactory;

public final class LogNoiseFilter extends AbstractFilter {

    private record Rules(
        boolean suppressInvalidProtocol,
        boolean suppressLegacyPing,
        List<String> lowerSubstrings
    ) {
    }

    private final AtomicBoolean attached = new AtomicBoolean(false);
    private volatile Rules rules = new Rules(false, false, List.of());

    public void update(PluginConfig.LogFilterSection config) {
        List<String> substrings = new ArrayList<>();
        if (config.blockedSubstrings != null) {
            for (String entry : config.blockedSubstrings) {
                if (entry != null && !entry.isBlank()) {
                    substrings.add(entry.toLowerCase(Locale.ROOT));
                }
            }
        }
        this.rules = new Rules(
            config.suppressInvalidProtocol,
            config.suppressLegacyPing,
            List.copyOf(substrings)
        );
    }

    public boolean attach(org.slf4j.Logger slf4jLogger) {
        if (!this.attached.compareAndSet(false, true)) {
            return true;
        }
        try {
            LoggerContextFactory factory = LogManager.getFactory();
            if (factory == null) {
                this.attached.set(false);
                return false;
            }
            if (LogManager.getContext(false) instanceof LoggerContext context) {
                context.getConfiguration().addFilter(this);
                context.updateLoggers();
                return true;
            }
            this.attached.set(false);
            return false;
        } catch (LinkageError | RuntimeException e) {
            this.attached.set(false);
            slf4jLogger.debug("Log4j2 filter unavailable on this runtime: {}", e.getMessage());
            return false;
        }
    }

    public void detach() {
        this.rules = new Rules(false, false, List.of());
        if (!this.attached.compareAndSet(true, false)) {
            return;
        }
        try {
            if (LogManager.getContext(false) instanceof LoggerContext context) {
                context.getConfiguration().removeFilter(this);
                context.updateLoggers();
            }
        } catch (LinkageError | RuntimeException ignored) {
            // Safe best-effort teardown during proxy shutdown.
        }
    }

    boolean shouldSuppress(String message) {
        if (message == null || message.isEmpty()) {
            return false;
        }

        Rules current = this.rules;
        if (!current.suppressInvalidProtocol && !current.suppressLegacyPing && current.lowerSubstrings.isEmpty()) {
            return false;
        }

        String lower = message.toLowerCase(Locale.ROOT);
        if (current.suppressInvalidProtocol && lower.contains("provided invalid protocol")) {
            return true;
        }
        if (current.suppressLegacyPing
            && (lower.contains("is pinging the server with version legacy")
                || lower.contains("legacy ping"))) {
            return true;
        }
        for (String blocked : current.lowerSubstrings) {
            if (lower.contains(blocked)) {
                return true;
            }
        }
        return false;
    }

    private Result evaluateText(String text) {
        return this.shouldSuppress(text) ? Result.DENY : Result.NEUTRAL;
    }

    @Override
    public Result filter(LogEvent event) {
        Message msg = event != null ? event.getMessage() : null;
        return msg != null ? this.evaluateText(msg.getFormattedMessage()) : Result.NEUTRAL;
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
        return this.evaluateText(msg);
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
        return msg != null ? this.evaluateText(msg.toString()) : Result.NEUTRAL;
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
        return msg != null ? this.evaluateText(msg.getFormattedMessage()) : Result.NEUTRAL;
    }
}
