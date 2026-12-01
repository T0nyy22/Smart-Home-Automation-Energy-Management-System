package com.smarthome.model.user;

import java.util.HashSet;
import java.util.Set;

public class User {
    public enum Role { OWNER, MEMBER, GUEST }

    private final String username;
    private final Role role;
    private final Set<String> allowedRooms = new HashSet<>();

    public User(String username, Role role) {
        this.username = username;
        this.role = role;
    }

    public void allowRoom(String roomName) {
        allowedRooms.add(roomName);
    }

    public boolean canAccessRoom(String roomName) {
        if (role == Role.OWNER || role == Role.MEMBER) {
            return true;
        }
        // GUEST can only control explicitly permitted rooms
        return allowedRooms.contains(roomName);
    }

    public String getUsername() { return username; }
    public Role getRole() { return role; }
}