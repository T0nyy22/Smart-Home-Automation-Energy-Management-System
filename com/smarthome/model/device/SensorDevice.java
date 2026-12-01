package com.smarthome.model.device;

import com.smarthome.model.monitoring.SensorObserver;
import java.util.ArrayList;
import java.util.List;

public class SensorDevice extends SmartDevice {
    public enum SensorType { TEMPERATURE_C, POWER_WATTS, MOTION }

    private final SensorType sensorType;
    private final List<SensorObserver> observers = new ArrayList<>();
    private double currentValue;

    public SensorDevice(String id, String name, String vendor, String roomName,
                        SensorType sensorType, double initialValue) {
        super(id, name, vendor, roomName, 1.5); // Low-power sensor
        this.sensorType = sensorType;
        this.currentValue = initialValue;
        this.powerOn = true; // Sensors stay active when powered
    }

    public void addObserver(SensorObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(SensorObserver observer) {
        observers.remove(observer);
    }

    public void updateReading(double newValue) {
        if (status == ConnectionStatus.FAULT) {
            return;
        }
        double previous = this.currentValue;
        this.currentValue = newValue;
        notifyObservers(previous, newValue);
    }

    private void notifyObservers(double previousValue, double newValue) {
        for (SensorObserver observer : new ArrayList<>(observers)) {
            observer.onSensorReadingChanged(this, previousValue, newValue);
        }
    }

    public SensorType getSensorType() { return sensorType; }
    public double getCurrentValue() { return currentValue; }

    public String getUnit() {
        return switch (sensorType) {
            case TEMPERATURE_C -> "°C";
            case POWER_WATTS -> "W";
            case MOTION -> " (1=Detected, 0=Clear)";
        };
    }

    @Override
    public String getStatusSummary() {
        return String.format("[%s] %s (%s) — Reading: %.1f%s",
                roomName, name, sensorType, currentValue, getUnit());
    }
}