package com.smarthome.model.monitoring;

public class InfoAlertHandler extends AlertHandler {
    @Override
    protected void process(Alert alert) {
        // Every alert is recorded in the general activity feed
        System.out.println("[FEED LOG] " + alert);
    }
}
