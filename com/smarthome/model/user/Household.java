package com.smarthome.model.user;

import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.energy.ComfortPolicy;
import com.smarthome.model.energy.EnergyPolicyStrategy;
import java.util.ArrayList;
import java.util.List;

public class Household {
    private final String name;
    private final DeviceGroup rootBuilding;
    private final List<User> members = new ArrayList<>();
    private EnergyPolicyStrategy activePolicy = new ComfortPolicy();

    public Household(String name) {
        this.name = name;
        this.rootBuilding = new DeviceGroup(name, "Building");
    }

    public void addMember(User user) {
        members.add(user);
    }

    public void setEnergyPolicy(EnergyPolicyStrategy policy) {
        this.activePolicy = policy;
        policy.applyPolicyTo(rootBuilding);
    }

    public EnergyPolicyStrategy getEnergyPolicy() {
        return activePolicy;
    }

    public String getName() { return name; }
    public DeviceGroup getRootBuilding() { return rootBuilding; }
    public List<User> getMembers() { return members; }
}