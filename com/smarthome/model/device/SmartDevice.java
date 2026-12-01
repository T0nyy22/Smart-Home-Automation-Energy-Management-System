package com.smarthome.model.device;

public abstract class SmartDevice implements DeviceComponent {
    public enum ConnectionStatus { ONLINE, OFFLINE, FAULT }

    protected final String id;
    protected final String name;
    protected final String vendor;
    protected final String roomName;
    protected boolean powerOn;
    protected double baseWatts;
    protected ConnectionStatus status = ConnectionStatus.ONLINE;

    protected SmartDevice(String id, String name, String vendor, String roomName, double baseWatts) {
        this.id = id;
        this.name = name;
        this.vendor = vendor;
        this.roomName = roomName;
        this.baseWatts = baseWatts;
    }

    @Override
    public void turnOn() {
        if (status == ConnectionStatus.FAULT) {
            throw new IllegalStateException(name + " is in FAULT state and cannot be turned on.");
        }
        this.powerOn = true;
    }

    @Override
    public void turnOff() {
        this.powerOn = false;
    }

    @Override
    public boolean isOn() { return powerOn; }

    @Override
    public double getPowerWatts() {
        return (powerOn && status == ConnectionStatus.ONLINE) ? baseWatts : 0.0;
    }

    public void setStatus(ConnectionStatus status) {
        this.status = status;
        if (status == ConnectionStatus.FAULT) {
            this.powerOn = false;
        }
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getRoomName() { return roomName; }

    public String getVendor() { return vendor; }
    public ConnectionStatus getStatus() { return status; }

    @Override
    public String getStatusSummary() {
        return String.format("[%s] %s (%s) — %s | %.1fW",
                roomName, name, vendor, powerOn ? "ON" : "OFF", getPowerWatts());
    }
}