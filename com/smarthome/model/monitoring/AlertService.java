package com.smarthome.model.monitoring;

import com.smarthome.model.device.SensorDevice;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlertService implements SensorObserver {
    private final List<Alert> alerts = new ArrayList<>();
    private double tempWarningThreshold = 30.0;
    private double tempCriticalThreshold = 38.0;
    private double powerWarningThreshold = 1500.0;
    private double powerCriticalThreshold = 2500.0;
    private final AlertHandler escalationChain;

    public AlertService() {
        InfoAlertHandler infoHandler = new InfoAlertHandler();
        WarningAlertHandler warningHandler = new WarningAlertHandler();
        CriticalAlertHandler criticalHandler = new CriticalAlertHandler();
        infoHandler.setNext(warningHandler).setNext(criticalHandler);
        this.escalationChain = infoHandler;
    }

    @Override
    public void onSensorReadingChanged(SensorDevice sensor, double previousValue, double newValue) {
        if (sensor.getSensorType() == SensorDevice.SensorType.TEMPERATURE_C) {
            if (newValue >= tempCriticalThreshold) {
                recordAndRoute(new Alert(Alert.Severity.CRITICAL, sensor.getName(),
                        String.format("Critical high temperature %.1f°C in %s!", newValue, sensor.getRoomName())));
            } else if (newValue >= tempWarningThreshold) {
                recordAndRoute(new Alert(Alert.Severity.WARNING, sensor.getName(),
                        String.format("Elevated temperature %.1f°C in %s.", newValue, sensor.getRoomName())));
            }
        } else if (sensor.getSensorType() == SensorDevice.SensorType.POWER_WATTS) {
            if (newValue >= powerCriticalThreshold) {
                recordAndRoute(new Alert(Alert.Severity.CRITICAL, sensor.getName(),
                        String.format("Overload detected: %.1fW in %s!", newValue, sensor.getRoomName())));
            } else if (newValue >= powerWarningThreshold) {
                recordAndRoute(new Alert(Alert.Severity.WARNING, sensor.getName(),
                        String.format("High power draw: %.1fW in %s.", newValue, sensor.getRoomName())));
            }
        }
    }

    public void addManualAlert(Alert.Severity severity, String source, String message) {
        recordAndRoute(new Alert(severity, source, message));
    }

    private void recordAndRoute(Alert alert) {
        alerts.add(0, alert);
        escalationChain.handle(alert);
//        // Newest first
//        // Escalation routing example
//        switch (alert.getSeverity()) {
//            case CRITICAL -> System.out.println("[ESCALATE -> SMS/Push + Siren] " + alert);
//            case WARNING  -> System.out.println("[ROUTE -> Resident Feed & Push] " + alert);
//            case INFO     -> System.out.println("[LOG -> Activity Feed] " + alert);
//        }
    }

    public List<Alert> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }

    public List<Alert> getAlertsBySeverity(Alert.Severity severity) {
        return alerts.stream().filter(a -> a.getSeverity() == severity).toList();
    }
}