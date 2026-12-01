package com.smarthome.model.energy;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SmartLight;

public class EcoPolicy implements EnergyPolicyStrategy {
    @Override
    public String getPolicyName() {
        return "Eco";
    }

    @Override
    public String getDescription() {
        return "Caps light brightness at 50% and reduces simulated consumption by ~25%.";
    }

    @Override
    public double getConsumptionMultiplier() {
        return 0.75;
    }

    @Override
    public void applyPolicyTo(DeviceComponent component) {
        if (component instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                applyPolicyTo(child);
            }
        } else if (component instanceof SmartLight light) {
            if (light.getBrightness() > 50) {
                light.setBrightness(50);
            }
        }
    }
}