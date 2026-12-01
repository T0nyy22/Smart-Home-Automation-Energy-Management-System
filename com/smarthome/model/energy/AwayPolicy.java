package com.smarthome.model.energy;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SensorDevice;
import com.smarthome.model.device.SmartDevice;

public class AwayPolicy implements EnergyPolicyStrategy {
    @Override
    public String getPolicyName() {
        return "Away";
    }

    @Override
    public String getDescription() {
        return "Turns off active appliances/lights while keeping sensors active (~55% savings).";
    }

    @Override
    public double getConsumptionMultiplier() {
        return 0.45;
    }

    @Override
    public void applyPolicyTo(DeviceComponent component) {
        if (component instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                applyPolicyTo(child);
            }
        } else if (component instanceof SmartDevice device && !(device instanceof SensorDevice)) {
            device.turnOff();
        }
    }
}