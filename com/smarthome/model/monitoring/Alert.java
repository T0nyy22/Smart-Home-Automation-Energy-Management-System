package com.smarthome.model.monitoring;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Alert {
    public enum Severity { INFO, WARNING, CRITICAL }

    private final Severity severity;
    private final String sourceName;
    private final String message;
    private final LocalDateTime timestamp;

    public Alert(Severity severity, String sourceName, String message) {
        this.severity = severity;
        this.sourceName = sourceName;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public Severity getSeverity() { return severity; }
    public String getSourceName() { return sourceName; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        String time = timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return String.format("[%s] [%s] (%s) %s", time, severity, sourceName, message);
    }
}