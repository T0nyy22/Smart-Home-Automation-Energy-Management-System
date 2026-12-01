package com.smarthome.model.automation;

import com.smarthome.model.device.SensorDevice;
import com.smarthome.model.monitoring.Alert;
import com.smarthome.model.monitoring.AlertService;
import com.smarthome.model.monitoring.SensorObserver;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutomationEngine implements SensorObserver {
    private final List<AutomationRule> rules = new ArrayList<>();
    private final List<String> globalExecutionLog = new ArrayList<>();
    private AlertService alertService;

    public void setAlertService(AlertService alertService) {
        this.alertService = alertService;
    }

    public void addRule(AutomationRule rule) {
        rules.add(rule);
    }

    public List<AutomationRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    @Override
    public void onSensorReadingChanged(SensorDevice sensor, double previousValue, double newValue) {
        for (AutomationRule rule : rules) {
            if (rule.evaluateSensor(sensor, newValue)) {
                String reason = String.format("Sensor %s: %.1f -> %.1f", sensor.getName(), previousValue, newValue);
                recordExecution(rule, reason);
            }
        }
    }

    public void evaluateScheduleTick(LocalTime simulatedTime) {
        for (AutomationRule rule : rules) {
            if (rule.evaluateSchedule(simulatedTime)) {
                String reason = "Schedule match at " + simulatedTime;
                recordExecution(rule, reason);
            }
        }
    }

    private void recordExecution(AutomationRule rule, String reason) {
        rule.execute(reason);
        String targetName = rule.getTarget() != null ? rule.getTarget().getName() : "N/A";
        String entry = String.format("Rule '%s' -> %s on '%s' (%s)",
                rule.getName(), rule.getActionType(), targetName, reason);
        globalExecutionLog.add(0, entry);

        if (alertService != null) {
            alertService.addManualAlert(
                    Alert.Severity.INFO,
                    "Automation: " + rule.getName(),
                    rule.getActionType() + " applied to '" + targetName + "' (" + reason + ")"
            );
        }
    }

    public List<String> getGlobalExecutionLog() {
        return Collections.unmodifiableList(globalExecutionLog);
    }
}