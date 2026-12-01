package com.smarthome.model.device;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeviceGroup implements DeviceComponent {
    private final String id;
    private final String name;
    private final String groupType; // e.g., "Building", "Floor", "Room", "Custom Group"
    private final List<DeviceComponent> children = new ArrayList<>();

    public DeviceGroup(String name, String groupType) {
        this.id = "GRP-" + name.toLowerCase().replaceAll("\\s+", "-");
        this.name = name;
        this.groupType = groupType;
    }

    public void add(DeviceComponent component) {
        children.add(component);
    }

    public void remove(DeviceComponent component) {
        children.remove(component);
    }

    public List<DeviceComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void turnOn() {
        for (DeviceComponent child : children) {
            child.turnOn();
        }
    }

    @Override
    public void turnOff() {
        for (DeviceComponent child : children) {
            child.turnOff();
        }
    }

    @Override
    public boolean isOn() {
        return children.stream().anyMatch(DeviceComponent::isOn);
    }

    @Override
    public double getPowerWatts() {
        return children.stream().mapToDouble(DeviceComponent::getPowerWatts).sum();
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getRoomName() { return name; }

    public String getGroupType() { return groupType; }

    @Override
    public String getStatusSummary() {
        return String.format("%s [%s] — %d items | Total: %.1fW",
                name, groupType, children.size(), getPowerWatts());
    }
}