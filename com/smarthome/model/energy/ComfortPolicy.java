package com.smarthome.model.energy;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SmartLight;

public class ComfortPolicy implements EnergyPolicyStrategy {
    @Override
    public String getPolicyName() {
        return "Comfort";
    }

    @Override
    public String getDescription() {
        return "Prioritizes comfort with full light brightness (85%) and standard consumption.";
    }

    @Override
    public double getConsumptionMultiplier() {
        return 1.0;
    }

    @Override
    public void applyPolicyTo(DeviceComponent component) {
        if (component instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                applyPolicyTo(child);
            }
        } else if (component instanceof SmartLight light) {
            light.setBrightness(85);
        }
    }
}