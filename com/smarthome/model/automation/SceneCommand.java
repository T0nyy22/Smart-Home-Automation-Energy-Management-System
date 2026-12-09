package com.smarthome.model.automation;

import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SmartDevice;
import java.util.LinkedHashMap;
import java.util.Map;

public class SceneCommand implements DeviceCommand {
    private final Scene scene;
    private final Map<SmartDevice, Boolean> previousStates = new LinkedHashMap<>();

    public SceneCommand(Scene scene) {
        this.scene = scene;
    }

    private void snapshotStates(DeviceComponent component) {
        if (component instanceof SmartDevice device) {
            previousStates.putIfAbsent(device, device.isOn());
        } else if (component instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                snapshotStates(child);
            }
        }
    }

    @Override
    public String getDescription() {
        return "Scene '" + scene.getName() + "' (" + scene.getActionType() + ")";
    }

    @Override
    public void execute() {
        previousStates.clear();
        for (DeviceComponent target : scene.getTargets()) {
            snapshotStates(target);
        }
        scene.activate();
    }

    @Override
    public void undo() {
        for (Map.Entry<SmartDevice, Boolean> entry : previousStates.entrySet()) {
            SmartDevice device = entry.getKey();
            if (device.getStatus() != SmartDevice.ConnectionStatus.FAULT) {
                if (entry.getValue()) {
                    device.turnOn();
                } else {
                    device.turnOff();
                }
            }
        }
    }
}
