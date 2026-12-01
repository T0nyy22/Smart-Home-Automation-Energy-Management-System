package com.smarthome.model.user;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuthService {
    private final List<User> users = new ArrayList<>();
    private User currentUser;

    public AuthService() {
        User owner = new User("admin", User.Role.OWNER);
        User member = new User("resident", User.Role.MEMBER);
        User guest = new User("guest", User.Role.GUEST);
        guest.allowRoom("Living Room"); // Guest can only access Living Room by default

        users.add(owner);
        users.add(member);
        users.add(guest);
        this.currentUser = owner;
    }

    public User registerUser(String username, User.Role role, List<String> allowedRoomsForGuest) {
        User user = new User(username, role);
        if (role == User.Role.GUEST && allowedRoomsForGuest != null) {
            for (String room : allowedRoomsForGuest) {
                user.allowRoom(room);
            }
        }
        users.add(user);
        return user;
    }

    public void switchUser(User user) {
        if (user != null) {
            this.currentUser = user;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }
}