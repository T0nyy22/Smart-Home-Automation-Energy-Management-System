package com.smarthome.model.monitoring;

public class CriticalAlertHandler extends AlertHandler {
    @Override
    protected void process(Alert alert) {
        if (alert.getSeverity() == Alert.Severity.CRITICAL) {
            System.out.println("[CRITICAL ESCALATION -> SMS/ALARM] " + alert);
        }
    }
}
