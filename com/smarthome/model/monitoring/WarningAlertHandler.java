package com.smarthome.model.monitoring;

public class WarningAlertHandler extends AlertHandler {
    @Override
    protected void process(Alert alert) {
        if (alert.getSeverity() == Alert.Severity.WARNING || alert.getSeverity() == Alert.Severity.CRITICAL) {
            System.out.println("[RESIDENT NOTIFICATION] " + alert);
        }
    }
}
