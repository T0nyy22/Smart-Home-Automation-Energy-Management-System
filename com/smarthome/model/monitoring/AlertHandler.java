package com.smarthome.model.monitoring;

public abstract class AlertHandler {
    private AlertHandler next;

    public AlertHandler setNext(AlertHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(Alert alert) {
        process(alert);
        if (next != null) {
            next.handle(alert);
        }
    }

    protected abstract void process(Alert alert);
}
