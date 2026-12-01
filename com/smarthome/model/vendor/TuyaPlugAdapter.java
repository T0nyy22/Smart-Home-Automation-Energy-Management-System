package com.smarthome.model.vendor;

import com.smarthome.model.device.SmartPlug;

public class TuyaPlugAdapter extends SmartPlug {
    private final LegacyTuyaPlugAPI legacyApi;

    public TuyaPlugAdapter(String id, String name, String roomName, LegacyTuyaPlugAPI legacyApi) {
        super(id, name, "Tuya Legacy", roomName, legacyApi.readMilliwatts() / 1000.0);
        this.legacyApi = legacyApi;
    }

    @Override
    public void turnOn() {
        if (status == ConnectionStatus.FAULT) {
            throw new IllegalStateException(name + " is in FAULT state.");
        }
        legacyApi.setRelay(1);
        this.powerOn = true;
    }

    @Override
    public void turnOff() {
        legacyApi.setRelay(0);
        this.powerOn = false;
    }

    @Override
    public double getPowerWatts() {
        if (!powerOn || status != ConnectionStatus.ONLINE) return 0.0;
        return legacyApi.readMilliwatts() / 1000.0;
    }

    @Override
    public void setConnectedLoadWatts(double watts) {
        super.setConnectedLoadWatts(watts);
        legacyApi.configureMilliwatts((int) Math.round(watts * 1000.0));
    }
}