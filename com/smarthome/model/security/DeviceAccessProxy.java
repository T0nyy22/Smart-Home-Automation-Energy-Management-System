package com.smarthome.model.security;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.user.User;

public class DeviceAccessProxy implements DeviceComponent {
    private final DeviceComponent target;
    private final User currentUser;

    public DeviceAccessProxy(DeviceComponent target, User currentUser) {
        this.target = target;
        this.currentUser = currentUser;
    }

    private void checkPermission(String action) {
        if (!currentUser.canAccessRoom(target.getRoomName())) {
            throw new SecurityException(
                    String.format("Access Denied: User '%s' (%s) cannot '%s' in '%s'.",
                            currentUser.getUsername(), currentUser.getRole(), action, target.getRoomName())
            );
        }
    }

    @Override
    public void turnOn() {
        checkPermission("turnOn");
        target.turnOn();
    }

    @Override
    public void turnOff() {
        checkPermission("turnOff");
        target.turnOff();
    }

    @Override
    public boolean isOn() {
        return target.isOn();
    }

    @Override
    public double getPowerWatts() {
        return target.getPowerWatts();
    }

    @Override
    public String getId() { return target.getId(); }

    @Override
    public String getName() { return target.getName(); }

    @Override
    public String getRoomName() { return target.getRoomName(); }

    @Override
    public String getStatusSummary() {
        return target.getStatusSummary();
    }

    public DeviceComponent getRealComponent() {
        return target;
    }
}