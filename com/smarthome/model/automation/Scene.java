package com.smarthome.model.automation;

import com.smarthome.model.device.DeviceComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scene {
    private final String name;
    private final List<DeviceComponent> targets = new ArrayList<>();
    private final AutomationRule.ActionType actionType;

    public Scene(String name, AutomationRule.ActionType actionType) {
        this.name = name;
        this.actionType = actionType;
    }

    public void addTarget(DeviceComponent component) {
        targets.add(component);
    }

    public List<DeviceComponent> getTargets() {
        return Collections.unmodifiableList(targets);
    }

    public void activate() {
        for (DeviceComponent target : targets) {
            if (actionType == AutomationRule.ActionType.TURN_ON) {
                target.turnOn();
            } else {
                target.turnOff();
            }
        }
    }

    public String getName() { return name; }
    public AutomationRule.ActionType getActionType() { return actionType; }
}