package com.smarthome.model.energy;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SmartLight;

public interface EnergyPolicyStrategy {
    String getPolicyName();
    String getDescription();

    /**
     * Multiplier applied to simulated power consumption (1.0 = baseline).
     */
    double getConsumptionMultiplier();

    /**
     * Applies policy-specific adjustments across a device or room/building group.
     */
    void applyPolicyTo(DeviceComponent component);
}