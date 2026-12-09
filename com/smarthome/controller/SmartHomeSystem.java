package com.smarthome.controller;
import com.smarthome.model.automation.DeviceCommand;
import com.smarthome.model.automation.SceneCommand;
import com.smarthome.model.automation.CommandInvoker;
import com.smarthome.model.automation.AutomationEngine;
import com.smarthome.model.automation.AutomationRule;
import com.smarthome.model.automation.Scene;
import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SensorDevice;
import com.smarthome.model.device.SmartDevice;
import com.smarthome.model.device.SmartLight;
import com.smarthome.model.device.SmartPlug;
import com.smarthome.model.device.SmartThermostat;
import com.smarthome.model.energy.AwayPolicy;
import com.smarthome.model.energy.ComfortPolicy;
import com.smarthome.model.energy.EcoPolicy;
import com.smarthome.model.energy.EnergyPolicyStrategy;
import com.smarthome.model.energy.EnergyReportService;
import com.smarthome.model.monitoring.Alert;
import com.smarthome.model.monitoring.AlertService;
import com.smarthome.model.security.DeviceAccessProxy;
import com.smarthome.model.user.AuthService;
import com.smarthome.model.user.Household;
import com.smarthome.model.user.User;
import com.smarthome.model.vendor.EcoLinkVendorFactory;
import com.smarthome.model.vendor.LegacyTuyaPlugAPI;
import com.smarthome.model.vendor.PhilipsVendorFactory;
import com.smarthome.model.vendor.SmartVendorFactory;
import com.smarthome.model.vendor.TuyaPlugAdapter;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Timer;

public class SmartHomeSystem {
    private final Household household;
    private final AuthService authService;
    private final AlertService alertService;
    private final AutomationEngine automationEngine;
    private final EnergyReportService energyReportService;
    private final CommandInvoker commandInvoker = new CommandInvoker();
    private final Map<String, SmartVendorFactory> vendorFactories = new LinkedHashMap<>();
    private final Map<String, DeviceGroup> roomsByName = new LinkedHashMap<>();
    private final List<SensorDevice> sensors = new ArrayList<>();
    private final List<Scene> scenes = new ArrayList<>();
    private final List<Runnable> uiListeners = new ArrayList<>();

    private LocalTime simulatedTime = LocalTime.of(22, 58);
    private final Timer simulationTimer;

    public SmartHomeSystem() {
        this.household = new Household("Smart Villa");
        this.authService = new AuthService();
        this.alertService = new AlertService();
        this.automationEngine = new AutomationEngine();
        this.automationEngine.setAlertService(this.alertService);
        this.energyReportService = new EnergyReportService(0.18, 6.0); // $0.18/kWh, 6 active hrs/day

        vendorFactories.put("Philips Hue", new PhilipsVendorFactory());
        vendorFactories.put("EcoLink", new EcoLinkVendorFactory());

        for (User u : authService.getUsers()) {
            household.addMember(u);
        }

        seedSampleHome();

        // Simulation tick every 4 seconds (advances simulated clock by 1 minute)
        this.simulationTimer = new Timer(4000, e -> {
            simulatedTime = simulatedTime.plusMinutes(1);
            automationEngine.evaluateScheduleTick(simulatedTime);
            notifyUiListeners();
        });
        this.simulationTimer.start();
    }

    private void seedSampleHome() {
        DeviceGroup groundFloor = new DeviceGroup("Ground Floor", "Floor");
        DeviceGroup livingRoom = new DeviceGroup("Living Room", "Room");
        DeviceGroup kitchen = new DeviceGroup("Kitchen", "Room");
        DeviceGroup eveningLightsGroup = new DeviceGroup("Evening Lights", "Custom Group");

        roomsByName.put("Living Room", livingRoom);
        roomsByName.put("Kitchen", kitchen);

        SmartVendorFactory philips = vendorFactories.get("Philips Hue");
        SmartVendorFactory ecoLink = vendorFactories.get("EcoLink");

        SmartLight livingLight = philips.createLight("L-101", "Ceiling Spot", "Living Room");
        livingLight.turnOn();
        SmartLight kitchenLight = ecoLink.createLight("L-102", "Counter LED", "Kitchen");
        kitchenLight.turnOn();

        SmartThermostat livingThermostat = new SmartThermostat("T-201", "Main Thermostat", "EcoLink", "Living Room");
        livingThermostat.turnOn();

        SmartPlug coffeePlug = philips.createPlug("P-301", "Coffee Maker Plug", "Kitchen", 900.0);

        // Adapter pattern: integrate legacy Tuya plug
        LegacyTuyaPlugAPI legacyHeaterApi = new LegacyTuyaPlugAPI("AA:BB:CC:11:22:33");
        legacyHeaterApi.configureMilliwatts(1800000); // 1800W
        TuyaPlugAdapter heaterAdapter = new TuyaPlugAdapter("P-302", "Space Heater (Legacy)", "Living Room", legacyHeaterApi);

        // Observer pattern: sensors notify AlertService and AutomationEngine
        SensorDevice tempSensor = new SensorDevice(
                "S-401", "Living Room Temp", "EcoLink", "Living Room",
                SensorDevice.SensorType.TEMPERATURE_C, 24.5
        );
        tempSensor.addObserver(alertService);
        tempSensor.addObserver(automationEngine);
        sensors.add(tempSensor);

        SensorDevice powerSensor = new SensorDevice(
                "S-402", "Home Load Meter", "Philips Hue", "Kitchen",
                SensorDevice.SensorType.POWER_WATTS, 920.0
        );
        powerSensor.addObserver(alertService);
        powerSensor.addObserver(automationEngine);
        sensors.add(powerSensor);

        livingRoom.add(livingLight);
        livingRoom.add(livingThermostat);
        livingRoom.add(heaterAdapter);
        livingRoom.add(tempSensor);

        kitchen.add(kitchenLight);
        kitchen.add(coffeePlug);
        kitchen.add(powerSensor);

        groundFloor.add(livingRoom);
        groundFloor.add(kitchen);
        household.getRootBuilding().add(groundFloor);

        eveningLightsGroup.add(livingLight);
        eveningLightsGroup.add(kitchenLight);
        household.getRootBuilding().add(eveningLightsGroup);

        // Scenes
        Scene goodNight = new Scene("Good Night", AutomationRule.ActionType.TURN_OFF);
        goodNight.addTarget(eveningLightsGroup);
        goodNight.addTarget(heaterAdapter);
        scenes.add(goodNight);

        Scene awayScene = new Scene("Away", AutomationRule.ActionType.TURN_OFF);
        awayScene.addTarget(groundFloor);
        scenes.add(awayScene);

        // Builder pattern: construct automation rules
        AutomationRule overheatShutoff = new AutomationRule.Builder("Overheat Heater Cutoff")
                .onSensorThreshold(tempSensor, AutomationRule.Operator.GREATER_THAN, 32.0)
                .targetComponent(heaterAdapter)
                .performAction(AutomationRule.ActionType.TURN_OFF)
                .enabled(true)
                .build();

        AutomationRule nightLightsOff = new AutomationRule.Builder("11 PM Lights Off")
                .atScheduledTime(LocalTime.of(23, 0))
                .targetComponent(eveningLightsGroup)
                .performAction(AutomationRule.ActionType.TURN_OFF)
                .enabled(true)
                .build();

        automationEngine.addRule(overheatShutoff);
        automationEngine.addRule(nightLightsOff);
    }

    // Proxy-guarded actions for UI
    public void toggleComponentPower(DeviceComponent component, boolean turnOn) {
        DeviceAccessProxy proxy = new DeviceAccessProxy(component, authService.getCurrentUser());
        try {
            if (turnOn) {
                proxy.turnOn();
            } else {
                proxy.turnOff();
            }
            alertService.addManualAlert(Alert.Severity.INFO, authService.getCurrentUser().getUsername(),
                    (turnOn ? "Turned ON " : "Turned OFF ") + component.getName());
        } catch (SecurityException | IllegalStateException ex) {
            alertService.addManualAlert(Alert.Severity.WARNING, component.getName(), ex.getMessage());
        }
        notifyUiListeners();
    }

    public void addVendorDevice(String vendorName, String deviceType, String name, String roomName, double loadWatts) {
        SmartVendorFactory factory = vendorFactories.get(vendorName);
        DeviceGroup room = roomsByName.get(roomName);
        if (factory == null || room == null) return;

        String id = "DEV-" + System.currentTimeMillis() % 10000;
        SmartDevice created = "Plug".equalsIgnoreCase(deviceType)
                ? factory.createPlug(id, name, roomName, loadWatts)
                : factory.createLight(id, name, roomName);

        room.add(created);
        alertService.addManualAlert(Alert.Severity.INFO, vendorName,
                "Registered " + created.getName() + " in " + roomName);
        notifyUiListeners();
    }

    public void activateScene(Scene scene) {
        try {
            commandInvoker.runCommand(new SceneCommand(scene));
            alertService.addManualAlert(Alert.Severity.INFO, "Scene", "Activated scene: " + scene.getName());
        } catch (IllegalStateException ex) {
            alertService.addManualAlert(Alert.Severity.WARNING, scene.getName(), ex.getMessage());
        }
        notifyUiListeners();
    }

    public void undoLastScene() {
        DeviceCommand undone = commandInvoker.undoLast();
        if (undone != null) {
            alertService.addManualAlert(Alert.Severity.INFO, "Undo", "Reverted " + undone.getDescription());
        } else {
            alertService.addManualAlert(Alert.Severity.INFO, "Undo", "No scene command to undo.");
        }
        notifyUiListeners();
    }

    public void updateSensorValue(SensorDevice sensor, double newValue) {
        sensor.updateReading(newValue);
        notifyUiListeners();
    }

    public void setDeviceFault(SmartDevice device, boolean fault) {
        device.setStatus(fault ? SmartDevice.ConnectionStatus.FAULT : SmartDevice.ConnectionStatus.ONLINE);
        if (fault) {
            alertService.addManualAlert(Alert.Severity.CRITICAL, device.getName(),
                    "Device entered FAULT status in " + device.getRoomName() + "!");
        } else {
            alertService.addManualAlert(Alert.Severity.INFO, device.getName(),
                    "Device recovered to ONLINE status.");
        }
        notifyUiListeners();
    }

    public void switchPolicy(String policyName) {
        EnergyPolicyStrategy strategy = switch (policyName) {
            case "Eco" -> new EcoPolicy();
            case "Away" -> new AwayPolicy();
            default -> new ComfortPolicy();
        };
        household.setEnergyPolicy(strategy);
        alertService.addManualAlert(Alert.Severity.INFO, "Energy Policy",
                "Switched active policy to " + strategy.getPolicyName());
        notifyUiListeners();
    }

    public void registerUiListener(Runnable listener) {
        uiListeners.add(listener);
    }

    public void notifyUiListeners() {
        for (Runnable listener : uiListeners) {
            listener.run();
        }
    }

    public Household getHousehold() { return household; }
    public AuthService getAuthService() { return authService; }
    public AlertService getAlertService() { return alertService; }
    public AutomationEngine getAutomationEngine() { return automationEngine; }
    public EnergyReportService getEnergyReportService() { return energyReportService; }
    public Map<String, SmartVendorFactory> getVendorFactories() { return vendorFactories; }
    public Map<String, DeviceGroup> getRoomsByName() { return roomsByName; }
    public List<SensorDevice> getSensors() { return sensors; }
    public List<Scene> getScenes() { return scenes; }
    public LocalTime getSimulatedTime() { return simulatedTime; }
    public CommandInvoker getCommandInvoker() { return commandInvoker; }
}