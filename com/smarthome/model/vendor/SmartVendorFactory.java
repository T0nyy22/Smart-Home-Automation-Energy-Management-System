package com.smarthome.model.vendor;

import com.smarthome.model.device.SmartLight;
import com.smarthome.model.device.SmartPlug;

public interface SmartVendorFactory {
    String getVendorName();
    SmartLight createLight(String id, String name, String roomName);
    SmartPlug createPlug(String id, String name, String roomName, double loadWatts);
}