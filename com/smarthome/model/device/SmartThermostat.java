package com.smarthome.model.device;

public class SmartThermostat extends SmartDevice {
    private double targetTemperatureC = 22.0;
    private String hvacMode = "AUTO"; // COOL, HEAT, AUTO, OFF

    public SmartThermostat(String id, String name, String vendor, String roomName) {
        super(id, name, vendor, roomName, 1200.0);
    }

    public void setTargetTemperatureC(double targetTemperatureC) {
        this.targetTemperatureC = targetTemperatureC;
    }

    public double getTargetTemperatureC() {
        return targetTemperatureC;
    }

    public void setHvacMode(String hvacMode) {
        this.hvacMode = hvacMode;
        if ("OFF".equalsIgnoreCase(hvacMode)) {
            turnOff();
        } else {
            turnOn();
        }
    }

    public String getHvacMode() {
        return hvacMode;
    }

    @Override
    public String getStatusSummary() {
        return super.getStatusSummary() + String.format(" | Target: %.1f°C | Mode: %s",
                targetTemperatureC, hvacMode);
    }
}