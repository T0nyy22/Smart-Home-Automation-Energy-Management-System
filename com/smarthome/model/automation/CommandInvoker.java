package com.smarthome.model.automation;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandInvoker {
    private final Deque<DeviceCommand> history = new ArrayDeque<>();

    public void runCommand(DeviceCommand command) {
        command.execute();
        history.push(command);
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }

    public DeviceCommand undoLast() {
        if (history.isEmpty()) {
            return null;
        }
        DeviceCommand last = history.pop();
        last.undo();
        return last;
    }
}
