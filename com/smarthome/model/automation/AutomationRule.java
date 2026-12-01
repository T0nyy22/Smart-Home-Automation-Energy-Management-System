package com.smarthome.model.automation;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.SensorDevice;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutomationRule {
    public enum Operator { GREATER_THAN, LESS_THAN, EQUALS }
    public enum ActionType { TURN_ON, TURN_OFF }

    private final String name;
    private final SensorDevice triggerSensor;
    private final Operator operator;
    private final double threshold;
    private final LocalTime scheduledTime; // Optional recurring time trigger
    private final DeviceComponent target;
    private final ActionType actionType;
    private final List<String> executionHistory = new ArrayList<>();
    private boolean enabled;

    private AutomationRule(Builder builder) {
        this.name = builder.name;
        this.triggerSensor = builder.triggerSensor;
        this.operator = builder.operator;
        this.threshold = builder.threshold;
        this.scheduledTime = builder.scheduledTime;
        this.target = builder.target;
        this.actionType = builder.actionType;
        this.enabled = builder.enabled;
    }

    public boolean evaluateSensor(SensorDevice sensor, double value) {
        if (!enabled || triggerSensor == null || !triggerSensor.getId().equals(sensor.getId())) {
            return false;
        }
        return switch (operator) {
            case GREATER_THAN -> value > threshold;
            case LESS_THAN    -> value < threshold;
            case EQUALS       -> Double.compare(value, threshold) == 0;
        };
    }

    public boolean evaluateSchedule(LocalTime currentTime) {
        if (!enabled || scheduledTime == null || currentTime == null) {
            return false;
        }
        return currentTime.getHour() == scheduledTime.getHour()
                && currentTime.getMinute() == scheduledTime.getMinute();
    }

    public void execute(String reason) {
        if (target != null) {
            if (actionType == ActionType.TURN_ON) {
                target.turnOn();
            } else {
                target.turnOff();
            }
        }
        String log = String.format("Rule '%s' -> %s on '%s' (%s)",
                name, actionType, target != null ? target.getName() : "N/A", reason);
        executionHistory.add(0, log);
    }

    public String getName() { return name; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public DeviceComponent getTarget() { return target; }
    public ActionType getActionType() { return actionType; }
    public List<String> getExecutionHistory() { return Collections.unmodifiableList(executionHistory); }

    public static class Builder {
        private final String name;
        private SensorDevice triggerSensor;
        private Operator operator = Operator.GREATER_THAN;
        private double threshold = 0.0;
        private LocalTime scheduledTime;
        private DeviceComponent target;
        private ActionType actionType = ActionType.TURN_OFF;
        private boolean enabled = true;

        public Builder(String name) {
            this.name = name;
        }

        public Builder onSensorThreshold(SensorDevice sensor, Operator operator, double threshold) {
            this.triggerSensor = sensor;
            this.operator = operator;
            this.threshold = threshold;
            return this;
        }

        public Builder atScheduledTime(LocalTime time) {
            this.scheduledTime = time;
            return this;
        }

        public Builder targetComponent(DeviceComponent target) {
            this.target = target;
            return this;
        }

        public Builder performAction(ActionType actionType) {
            this.actionType = actionType;
            return this;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public AutomationRule build() {
            if (name == null || name.isBlank()) {
                throw new IllegalStateException("AutomationRule requires a non-blank name.");
            }
            if (target == null) {
                throw new IllegalStateException("AutomationRule requires a target DeviceComponent.");
            }
            return new AutomationRule(this);
        }
    }
}