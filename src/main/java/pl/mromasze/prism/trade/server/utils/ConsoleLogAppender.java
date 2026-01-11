package pl.mromasze.prism.trade.server.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

public class ConsoleLogAppender extends Handler {

    private static final List<String> logBuffer = Collections.synchronizedList(new ArrayList<>());
    private static final int MAX_LOGS = 100;
    private static final List<Consumer<String>> listeners = Collections.synchronizedList(new ArrayList<>());

    public ConsoleLogAppender() {
        setLevel(java.util.logging.Level.ALL);
    }

    @Override
    public void publish(LogRecord record) {
        if (!isLoggable(record)) {
            return;
        }
        
        // Simple formatting
        String message = "[" + record.getLevel() + "] " + record.getMessage();
        
        synchronized (logBuffer) {
            logBuffer.add(message);
            if (logBuffer.size() > MAX_LOGS) {
                logBuffer.remove(0);
            }
        }
        
        synchronized (listeners) {
            new ArrayList<>(listeners).forEach(listener -> listener.accept(message));
        }
    }

    @Override
    public void flush() {
        // No-op
    }

    @Override
    public void close() throws SecurityException {
        // No-op
    }
    
    public static List<String> getLogs() {
        synchronized (logBuffer) {
            return new ArrayList<>(logBuffer);
        }
    }
    
    public static void addListener(Consumer<String> listener) {
        listeners.add(listener);
    }
    
    public static void removeListener(Consumer<String> listener) {
        listeners.remove(listener);
    }
}