package com.smarthome.model.vendor;

// Simulated external/legacy SDK class with incompatible method signatures
public class LegacyTuyaPlugAPI {
    private final String deviceMac;
    private int relayState = 0; // 1 = active, 0 = cut
    private int milliwatts = 45000; // 45W default

    public LegacyTuyaPlugAPI(String deviceMac) {
        this.deviceMac = deviceMac;
    }

    public void setRelay(int state) {
        this.relayState = (state == 1) ? 1 : 0;
    }

    public int getRelay() {
        return relayState;
    }

    public int readMilliwatts() {
        return relayState == 1 ? milliwatts : 0;
    }

    public void configureMilliwatts(int mw) {
        this.milliwatts = Math.max(0, mw);
    }

    public String getDeviceMac() {
        return deviceMac;
    }
}