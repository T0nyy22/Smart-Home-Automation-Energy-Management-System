package com.smarthome.model.vendor;

import com.smarthome.model.device.SmartLight;
import com.smarthome.model.device.SmartPlug;

public class EcoLinkVendorFactory implements SmartVendorFactory {
    @Override
    public String getVendorName() { return "EcoLink"; }

    @Override
    public SmartLight createLight(String id, String name, String roomName) {
        SmartLight light = new SmartLight(id, name, getVendorName(), roomName);
        light.setBrightness(65);
        return light;
    }

    @Override
    public SmartPlug createPlug(String id, String name, String roomName, double loadWatts) {
        return new SmartPlug(id, name, getVendorName(), roomName, loadWatts);
    }
}