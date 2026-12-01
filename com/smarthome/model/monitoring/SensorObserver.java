package com.smarthome.model.monitoring;

import com.smarthome.model.device.SensorDevice;

public interface SensorObserver {
    void onSensorReadingChanged(SensorDevice sensor, double previousValue, double newValue);
}