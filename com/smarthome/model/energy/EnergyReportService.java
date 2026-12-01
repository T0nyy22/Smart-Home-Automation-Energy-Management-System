package com.smarthome.model.energy;

import com.smarthome.model.device.DeviceComponent;
import java.util.LinkedHashMap;
import java.util.Map;

public class EnergyReportService {
    private final double costPerKwh;
    private final double simulatedHoursPerDay;

    public EnergyReportService(double costPerKwh, double simulatedHoursPerDay) {
        this.costPerKwh = costPerKwh;
        this.simulatedHoursPerDay = simulatedHoursPerDay;
    }

    /**
     * Estimates daily kWh for a given active wattage (W) and policy strategy.
     */
    public double estimateDailyKwh(double currentWatts, EnergyPolicyStrategy policy) {
        double effectiveWatts = currentWatts * policy.getConsumptionMultiplier();
        return (effectiveWatts * simulatedHoursPerDay) / 1000.0;
    }

    public double estimateDailyCost(double dailyKwh) {
        return dailyKwh * costPerKwh;
    }

    /**
     * Returns daily kWh totals for Comfort, Eco, and Away given the current active wattage.
     */
    public Map<String, Double> comparePoliciesKwh(double currentWatts) {
        Map<String, Double> comparison = new LinkedHashMap<>();
        comparison.put("Comfort", estimateDailyKwh(currentWatts, new ComfortPolicy()));
        comparison.put("Eco", estimateDailyKwh(currentWatts, new EcoPolicy()));
        comparison.put("Away", estimateDailyKwh(currentWatts, new AwayPolicy()));
        return comparison;
    }

    /**
     * Calculates kWh saved under activePolicy compared to Comfort baseline.
     */
    public double calculateDailySavingsKwh(double currentWatts, EnergyPolicyStrategy activePolicy) {
        double comfortKwh = estimateDailyKwh(currentWatts, new ComfortPolicy());
        double activeKwh = estimateDailyKwh(currentWatts, activePolicy);
        return Math.max(0.0, comfortKwh - activeKwh);
    }
}