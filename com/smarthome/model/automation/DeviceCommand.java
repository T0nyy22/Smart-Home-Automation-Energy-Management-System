package com.smarthome.model.automation;

public interface DeviceCommand {
    String getDescription();
    void execute();
    void undo();
}