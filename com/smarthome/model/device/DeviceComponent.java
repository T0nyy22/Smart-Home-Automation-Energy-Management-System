package com.smarthome.model.device;

public interface DeviceComponent {
    String getId();
    String getName();
    String getRoomName();
    void turnOn();
    void turnOff();
    boolean isOn();
    double getPowerWatts();
    String getStatusSummary();
}