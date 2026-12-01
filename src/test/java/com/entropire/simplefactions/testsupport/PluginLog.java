package com.entropire.simplefactions.testsupport;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import com.entropire.simplefactions.SimpleFactions;

public final class PluginLog {

    private final List<LogRecord> records = new CopyOnWriteArrayList<>();

    private PluginLog() {}

    public static PluginLog capture() {
        PluginLog log = new PluginLog();
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                log.records.add(record);
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        });
        try {
            Field field = SimpleFactions.class.getDeclaredField("logger");
            field.setAccessible(true);
            field.set(null, logger);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not replace the plugin logger", e);
        }
        return log;
    }

    public boolean hasSevere() {
        return records.stream().anyMatch(record -> record.getLevel() == Level.SEVERE);
    }}
