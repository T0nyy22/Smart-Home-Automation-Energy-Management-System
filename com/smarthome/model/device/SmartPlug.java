package com.smarthome.model.device;

public class SmartPlug extends SmartDevice {
    private double connectedLoadWatts;

    public SmartPlug(String id, String name, String vendor, String roomName, double connectedLoadWatts) {
        super(id, name, vendor, roomName, connectedLoadWatts);
        this.connectedLoadWatts = connectedLoadWatts;
    }

    public void setConnectedLoadWatts(double watts) {
        this.connectedLoadWatts = Math.max(0.0, watts);
        this.baseWatts = this.connectedLoadWatts;
    }

    public double getConnectedLoadWatts() { return connectedLoadWatts; }
}