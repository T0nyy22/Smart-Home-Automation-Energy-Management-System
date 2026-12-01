# Smart Home Automation & Energy Management System

A Java Swing desktop application for simulating smart home supervision, role-based access control, room/group hierarchies, sensor-driven automation rules, alert escalation, and energy policy comparisons—without requiring physical hardware.

## Features

- **User Registration, Households & Roles:** Manage household accounts across `OWNER`, `MEMBER`, and `GUEST` roles with room-level access restrictions.
- **Device Integration & Catalog:** Register simulated lighting, climate, power plug, and sensor devices across multiple vendors, inspect power/state/fault status, and integrate legacy third-party plug APIs.
- **Rooms, Groups & Scenes:** Organize devices into hierarchical structures (building, floors, rooms, custom groups) and run batch actions or scenes (`Good Night`, `Away`).
- **Automation Rules & Schedules:** Build sensor-threshold and time-scheduled automation rules, inspect rule status, and view execution history.
- **Monitoring, Alerts & Escalation:** Simulate live sensor readings, classify and route alerts by severity (`INFO`, `WARNING`, `CRITICAL`), and trigger automated responses.
- **Energy Policies & Reporting:** Switch dynamically between `Comfort`, `Eco`, and `Away` strategies and compare estimated daily energy (`kWh`), cost, and savings.

## GoF Design Patterns Implemented

| Pattern | Category | Participating Classes | How It Is Used in the System |
| :--- | :--- | :--- | :--- |
| **Abstract Factory** | Creational | `SmartVendorFactory`, `PhilipsVendorFactory`, `EcoLinkVendorFactory`, `SmartLight`, `SmartPlug` | Creates families of vendor-specific simulated devices without hardcoding vendor classes in the UI. |
| **Builder** | Creational | `AutomationRule`, `AutomationRule.Builder` | Constructs `AutomationRule` instances step-by-step with sensor triggers, thresholds, schedules, targets, and actions. |
| **Adapter** | Structural | `LegacyTuyaPlugAPI`, `TuyaPlugAdapter`, `SmartPlug` | Adapts a legacy plug API (integer relay flags and milliwatts) to the unified `SmartPlug` / `DeviceComponent` interface (booleans and watts). |
| **Composite** | Structural | `DeviceComponent`, `SmartDevice`, `DeviceGroup` | Treats individual devices and nested groups (floors, rooms, custom groups) uniformly so power operations propagate down the hierarchy. |
| **Proxy** | Structural | `DeviceAccessProxy`, `DeviceComponent`, `User` | Intercepts device/group control requests and enforces `OWNER` / `MEMBER` / `GUEST` room access permissions. |
| **Observer** | Behavioral | `SensorDevice`, `SensorObserver`, `AlertService`, `AutomationEngine` | Notifies subscribers (`AlertService` and `AutomationEngine`) when sensor readings change to evaluate rules and raise alerts. |
| **Strategy** | Behavioral | `EnergyPolicyStrategy`, `ComfortPolicy`, `EcoPolicy`, `AwayPolicy`, `EnergyReportService` | Encapsulates interchangeable energy policies (`Comfort`, `Eco`, `Away`) that adjust device behavior and scale simulated daily consumption and savings. |

## Project Structure

```text
src/com/smarthome/
├── Main.java
├── controller/
│   └── SmartHomeSystem.java
├── model/
│   ├── automation/
│   │   ├── AutomationEngine.java
│   │   ├── AutomationRule.java
│   │   └── Scene.java
│   ├── device/
│   │   ├── DeviceComponent.java
│   │   ├── DeviceGroup.java
│   │   ├── SensorDevice.java
│   │   ├── SmartDevice.java
│   │   ├── SmartLight.java
│   │   ├── SmartPlug.java
│   │   └── SmartThermostat.java
│   ├── energy/
│   │   ├── AwayPolicy.java
│   │   ├── ComfortPolicy.java
│   │   ├── EcoPolicy.java
│   │   ├── EnergyPolicyStrategy.java
│   │   └── EnergyReportService.java
│   ├── monitoring/
│   │   ├── Alert.java
│   │   ├── AlertService.java
│   │   └── SensorObserver.java
│   ├── security/
│   │   └── DeviceAccessProxy.java
│   ├── user/
│   │   ├── AuthService.java
│   │   ├── Household.java
│   │   └── User.java
│   └── vendor/
│       ├── EcoLinkVendorFactory.java
│       ├── LegacyTuyaPlugAPI.java
│       ├── PhilipsVendorFactory.java
│       ├── SmartVendorFactory.java
│       └── TuyaPlugAdapter.java
└── ui/
    └── MainDashboardFrame.java
