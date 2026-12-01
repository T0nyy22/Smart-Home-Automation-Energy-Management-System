package com.smarthome.model.device;

public class SmartLight extends SmartDevice {
    private int brightness = 80; // 0 to 100%

    public SmartLight(String id, String name, String vendor, String roomName) {
        super(id, name, vendor, roomName, 12.0);
    }

    public void setBrightness(int brightness) {
        this.brightness = Math.max(0, Math.min(100, brightness));
    }

    public int getBrightness() { return brightness; }

    @Override
    public double getPowerWatts() {
        if (!powerOn || status != ConnectionStatus.ONLINE) return 0.0;
        return baseWatts * (brightness / 100.0);
    }

    @Override
    public String getStatusSummary() {
        return super.getStatusSummary() + String.format(" | Brightness: %d%%", brightness);
    }
}