package com.smarthome.ui;

import com.smarthome.controller.SmartHomeSystem;
import com.smarthome.model.automation.AutomationRule;
import com.smarthome.model.automation.Scene;
import com.smarthome.model.device.DeviceComponent;
import com.smarthome.model.device.DeviceGroup;
import com.smarthome.model.device.SensorDevice;
import com.smarthome.model.device.SmartDevice;
import com.smarthome.model.monitoring.Alert;
import com.smarthome.model.user.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MainDashboardFrame extends JFrame {
    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private static final Color BG_APP = new Color(245, 247, 250);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BG_HINT = new Color(235, 243, 255);
    private static final Color ACCENT_PRIMARY = new Color(37, 99, 235);
    private static final Color BORDER_SUBTLE = new Color(218, 224, 232);

    private record ComponentNode(DeviceComponent component, int depth) {}

    private final SmartHomeSystem system;
    private final List<ComponentNode> displayNodes = new ArrayList<>();

    // Top bar
    private final JComboBox<User> userComboBox = new JComboBox<>();
    private final JComboBox<String> policyComboBox = new JComboBox<>(new String[]{"Comfort", "Eco", "Away"});
    private final JLabel clockBadge = new JLabel();
    private final JLabel loadBadge = new JLabel();

    // Tab 1: Rooms & Devices table
    private final DefaultTableModel deviceTableModel = new DefaultTableModel(
            new Object[]{"Hierarchy (Group / Device)", "Type / Scope", "Room", "State", "Power"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable deviceTable = new JTable(deviceTableModel);

    // Tab 2: Scenes & Rules table
    private final DefaultTableModel ruleTableModel = new DefaultTableModel(
            new Object[]{"Rule Name", "Status", "Target", "Action"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable ruleTable = new JTable(ruleTableModel);
    private final JTextArea ruleHistoryArea = new JTextArea(5, 60);

    // Tab 3: Monitoring & Simulator
    private final JComboBox<SensorDevice> sensorComboBox = new JComboBox<>();
    private final JSlider sensorValueSlider = new JSlider(0, 50, 25);
    private final JLabel sliderValueLabel = new JLabel("25.0");
    private final JTextArea sensorCardsArea = new JTextArea(5, 60);

    // Tab 4: Energy Reports table
    private final DefaultTableModel energyTableModel = new DefaultTableModel(
            new Object[]{"Policy", "Daily Energy (kWh)", "Est. Daily Cost", "Savings vs. Comfort"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable energyTable = new JTable(energyTableModel);
    private final JLabel energySummaryLabel = new JLabel();

    // Shared bottom feed (Alerts & Pattern Actions)
    private final JTextArea activityFeedArea = new JTextArea(6, 60);

    public MainDashboardFrame(SmartHomeSystem system) {
        super("Smart Home & Energy Management");
        this.system = system;
        applyModernLookAndFeel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 740);
        setMinimumSize(new Dimension(920, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);

        initLayout();
        system.registerUiListener(this::refreshAll);
        refreshAll();
    }

    private void applyModernLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}
        UIManager.put("defaultFont", FONT_REGULAR);
    }

    private void initLayout() {
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 14, 12, 14));

        add(buildHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BOLD);
        tabs.addTab("1. Rooms & Devices", buildDevicesTab());
        tabs.addTab("2. Scenes & Rules", buildScenesRulesTab());
        tabs.addTab("3. Sensors & Simulator", buildMonitoringTab());
        tabs.addTab("4. Energy & Policies", buildEnergyTab());

        JPanel centerStack = new JPanel(new BorderLayout(0, 10));
        centerStack.setOpaque(false);
        centerStack.add(tabs, BorderLayout.CENTER);
        centerStack.add(buildActivityFeedCard(), BorderLayout.SOUTH);

        add(centerStack, BorderLayout.CENTER);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Smart Home & Energy Dashboard");
        title.setFont(FONT_TITLE);
        JLabel subtitle = new JLabel("Switch user roles, control rooms/groups, test sensor rules, and compare energy policies.");
        subtitle.setForeground(new Color(90, 100, 115));
        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);

        for (User u : system.getAuthService().getUsers()) {
            userComboBox.addItem(u);
        }
        userComboBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.getUsername() + " [" + value.getRole() + "]");
            lbl.setBorder(new EmptyBorder(2, 6, 2, 6));
            return lbl;
        });
        userComboBox.addActionListener(e -> {
            system.getAuthService().switchUser((User) userComboBox.getSelectedItem());
            system.notifyUiListeners();
        });

        policyComboBox.addActionListener(e -> system.switchPolicy((String) policyComboBox.getSelectedItem()));

        clockBadge.setFont(FONT_BOLD);
        loadBadge.setFont(FONT_BOLD);
        loadBadge.setForeground(ACCENT_PRIMARY);

        rightControls.add(new JLabel("Role:"));
        rightControls.add(userComboBox);
        rightControls.add(new JLabel("Policy:"));
        rightControls.add(policyComboBox);
        rightControls.add(clockBadge);
        rightControls.add(new JLabel("|"));
        rightControls.add(loadBadge);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightControls, BorderLayout.EAST);
        return header;
    }

    private JPanel buildHintBanner(String text) {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(BG_HINT);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JLabel lbl = new JLabel("Tip: " + text);
        lbl.setFont(FONT_REGULAR);
        lbl.setForeground(new Color(30, 58, 138));
        banner.add(lbl, BorderLayout.CENTER);
        return banner;
    }

    private JPanel buildCard(String title, java.awt.Component content) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_BOLD);
        card.add(lbl, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(ACCENT_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel buildDevicesTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));

        tab.add(buildHintBanner(
                "Indented rows show child rooms and devices inside each group. Select any row and click Turn ON / Turn OFF."
        ), BorderLayout.NORTH);

        deviceTable.setRowHeight(26);
        deviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deviceTable.getTableHeader().setFont(FONT_BOLD);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);
        JButton onBtn = createPrimaryButton("Turn ON");
        JButton offBtn = new JButton("Turn OFF");
        JButton faultBtn = new JButton("Toggle Fault");

        onBtn.addActionListener(e -> {
            DeviceComponent sel = getSelectedDeviceComponent();
            if (sel != null) system.toggleComponentPower(sel, true);
        });
        offBtn.addActionListener(e -> {
            DeviceComponent sel = getSelectedDeviceComponent();
            if (sel != null) system.toggleComponentPower(sel, false);
        });
        faultBtn.addActionListener(e -> {
            DeviceComponent sel = getSelectedDeviceComponent();
            if (sel instanceof SmartDevice dev) {
                system.setDeviceFault(dev, dev.getStatus() != SmartDevice.ConnectionStatus.FAULT);
            }
        });
        actionRow.add(onBtn);
        actionRow.add(offBtn);
        actionRow.add(faultBtn);

        JPanel tableCardContent = new JPanel(new BorderLayout(0, 8));
        tableCardContent.setOpaque(false);
        tableCardContent.add(new JScrollPane(deviceTable), BorderLayout.CENTER);
        tableCardContent.add(actionRow, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> vendorBox = new JComboBox<>(system.getVendorFactories().keySet().toArray(new String[0]));
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Light", "Plug"});
        JComboBox<String> roomBox = new JComboBox<>(system.getRoomsByName().keySet().toArray(new String[0]));
        JTextField nameField = new JTextField("Smart Lamp", 12);
        JTextField wattsField = new JTextField("120", 6);
        JButton addBtn = createPrimaryButton("Add Device");

        addBtn.addActionListener(e -> {
            double watts = 100.0;
            try {
                watts = Double.parseDouble(wattsField.getText().trim());
            } catch (NumberFormatException ignored) {}
            system.addVendorDevice(
                    (String) vendorBox.getSelectedItem(),
                    (String) typeBox.getSelectedItem(),
                    nameField.getText().trim(),
                    (String) roomBox.getSelectedItem(),
                    watts
            );
        });

        gbc.gridy = 0;
        gbc.gridx = 0; form.add(new JLabel("Vendor:"), gbc);
        gbc.gridx = 1; form.add(vendorBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 3; form.add(typeBox, gbc);
        gbc.gridx = 4; form.add(new JLabel("Room:"), gbc);
        gbc.gridx = 5; form.add(roomBox, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Plug Watts:"), gbc);
        gbc.gridx = 3; form.add(wattsField, gbc);
        gbc.gridx = 5; form.add(addBtn, gbc);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(buildCard("Rooms, Groups & Devices", tableCardContent), BorderLayout.CENTER);
        center.add(buildCard("Register New Simulated Device", form), BorderLayout.SOUTH);

        tab.add(center, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildScenesRulesTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));



        tab.add(buildHintBanner(
                "Click a Scene button for instant room/group routines, or create a temperature rule and trigger it from Tab 3."
        ), BorderLayout.NORTH);

        JPanel scenesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        scenesPanel.setOpaque(false);
        JButton undoBtn = new JButton("Undo Last Scene");
        undoBtn.addActionListener(e -> system.undoLastScene());
        scenesPanel.add(undoBtn);
        for (Scene scene : system.getScenes()) {
            JButton btn = createPrimaryButton("Run \"" + scene.getName() + "\"");
            btn.addActionListener(e -> system.activateScene(scene));
            scenesPanel.add(btn);
        }

        JPanel createRuleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        createRuleRow.setOpaque(false);
        JTextField nameField = new JTextField("Auto Cool Cutoff", 14);
        JTextField tempField = new JTextField("31.0", 6);
        JButton createBtn = new JButton("Create Temp Rule");

        createBtn.addActionListener(e -> {
            if (!system.getSensors().isEmpty() && !displayNodes.isEmpty()) {
                double thresh = 31.0;
                try {
                    thresh = Double.parseDouble(tempField.getText().trim());
                } catch (NumberFormatException ignored) {}
                AutomationRule rule = new AutomationRule.Builder(nameField.getText().trim())
                        .onSensorThreshold(system.getSensors().get(0), AutomationRule.Operator.GREATER_THAN, thresh)
                        .targetComponent(displayNodes.get(0).component())
                        .performAction(AutomationRule.ActionType.TURN_OFF)
                        .enabled(true)
                        .build();
                system.getAutomationEngine().addRule(rule);
                system.notifyUiListeners();
            }
        });

        createRuleRow.add(new JLabel("Rule Name:"));
        createRuleRow.add(nameField);
        createRuleRow.add(new JLabel("Trigger Temp > (°C):"));
        createRuleRow.add(tempField);
        createRuleRow.add(createBtn);

        JPanel topControls = new JPanel(new GridLayout(2, 1, 0, 6));
        topControls.setOpaque(false);
        topControls.add(buildCard("Quick Scenes", scenesPanel));
        topControls.add(buildCard("New Sensor Automation Rule", createRuleRow));

        ruleTable.setRowHeight(24);
        ruleTable.getTableHeader().setFont(FONT_BOLD);
        ruleHistoryArea.setEditable(false);
        ruleHistoryArea.setFont(FONT_MONO);

        JPanel rulesSplit = new JPanel(new GridLayout(2, 1, 0, 8));
        rulesSplit.setOpaque(false);
        rulesSplit.add(new JScrollPane(ruleTable));
        rulesSplit.add(new JScrollPane(ruleHistoryArea));

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(topControls, BorderLayout.NORTH);
        body.add(buildCard("Active Rules & Execution History (Latest at Bottom)", rulesSplit), BorderLayout.CENTER);

        tab.add(body, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildMonitoringTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));

        tab.add(buildHintBanner(
                "Drag the slider above 32°C and click 'Push Reading' to trigger alerts and turn off the space heater."
        ), BorderLayout.NORTH);

        JPanel simPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        simPanel.setOpaque(false);

        for (SensorDevice s : system.getSensors()) {
            sensorComboBox.addItem(s);
        }
        sensorComboBox.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new JLabel(value == null ? "" : value.getName() + " (" + value.getRoomName() + ")"));

        sensorValueSlider.setMajorTickSpacing(10);
        sensorValueSlider.setPaintTicks(true);
        sensorValueSlider.setPaintLabels(true);
        sensorValueSlider.addChangeListener(e ->
                sliderValueLabel.setText(String.format("%.1f", (double) sensorValueSlider.getValue())));

        JButton pushBtn = createPrimaryButton("Push Reading");
        pushBtn.addActionListener(e -> {
            SensorDevice sel = (SensorDevice) sensorComboBox.getSelectedItem();
            if (sel != null) {
                system.updateSensorValue(sel, sensorValueSlider.getValue());
            }
        });

        simPanel.add(new JLabel("Sensor:"));
        simPanel.add(sensorComboBox);
        simPanel.add(sensorValueSlider);
        simPanel.add(sliderValueLabel);
        simPanel.add(pushBtn);

        sensorCardsArea.setEditable(false);
        sensorCardsArea.setFont(FONT_MONO);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(buildCard("Sensor Simulator", simPanel), BorderLayout.NORTH);
        body.add(buildCard("Current Sensor Readings", new JScrollPane(sensorCardsArea)), BorderLayout.CENTER);

        tab.add(body, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildEnergyTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(new EmptyBorder(10, 4, 4, 4));

        tab.add(buildHintBanner(
                "Compare estimated daily kWh, cost, and savings across Comfort, Eco, and Away policies."
        ), BorderLayout.NORTH);

        energyTable.setRowHeight(26);
        energyTable.getTableHeader().setFont(FONT_BOLD);
        energySummaryLabel.setFont(FONT_BOLD);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(energySummaryLabel, BorderLayout.NORTH);
        content.add(new JScrollPane(energyTable), BorderLayout.CENTER);

        tab.add(content, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildActivityFeedCard() {
        activityFeedArea.setEditable(false);
        activityFeedArea.setFont(FONT_MONO);
        return buildCard("Alerts & System Activity Log (Latest at Bottom)", new JScrollPane(activityFeedArea));
    }

    private DeviceComponent getSelectedDeviceComponent() {
        int row = deviceTable.getSelectedRow();
        if (row >= 0 && row < displayNodes.size()) {
            return displayNodes.get(row).component();
        }
        return null;
    }

    private void collectHierarchy(DeviceComponent comp, int depth, List<ComponentNode> out) {
        out.add(new ComponentNode(comp, depth));
        if (comp instanceof DeviceGroup group) {
            for (DeviceComponent child : group.getChildren()) {
                collectHierarchy(child, depth + 1, out);
            }
        }
    }

    private void setBottomAlignedText(JTextArea area, String text) {
        area.setText(text);
        area.setCaretPosition(area.getDocument().getLength());
    }

    private void refreshAll() {
        double totalWatts = system.getHousehold().getRootBuilding().getPowerWatts();
        clockBadge.setText("Clock: " + system.getSimulatedTime());
        loadBadge.setText(String.format("Load: %.1f W", totalWatts));

        // 1. Refresh indented group/device hierarchy table
        int selectedRow = deviceTable.getSelectedRow();
        displayNodes.clear();
        deviceTableModel.setRowCount(0);
        collectHierarchy(system.getHousehold().getRootBuilding(), 0, displayNodes);

        for (ComponentNode node : displayNodes) {
            DeviceComponent dc = node.component();
            String indent = "    ".repeat(node.depth());
            String prefix = node.depth() == 0 ? "" : "↳ ";
            String displayName = indent + prefix + dc.getName();

            String type = (dc instanceof DeviceGroup g) ? g.getGroupType() : dc.getClass().getSimpleName();
            String state;
            if (dc instanceof SmartDevice sd && sd.getStatus() == SmartDevice.ConnectionStatus.FAULT) {
                state = "FAULT";
            } else {
                state = dc.isOn() ? "ON" : "OFF";
            }
            deviceTableModel.addRow(new Object[]{
                    displayName,
                    type,
                    dc.getRoomName(),
                    state,
                    String.format("%.1f W", dc.getPowerWatts())
            });
        }
        if (selectedRow >= 0 && selectedRow < deviceTableModel.getRowCount()) {
            deviceTable.setRowSelectionInterval(selectedRow, selectedRow);
        }

        // 2. Refresh rules & execution log (oldest at top, latest at bottom)
        ruleTableModel.setRowCount(0);
        for (AutomationRule r : system.getAutomationEngine().getRules()) {
            ruleTableModel.addRow(new Object[]{
                    r.getName(),
                    r.isEnabled() ? "Enabled" : "Disabled",
                    r.getTarget() != null ? r.getTarget().getName() : "-",
                    r.getActionType()
            });
        }
        List<String> ruleLogs = system.getAutomationEngine().getGlobalExecutionLog();
        StringBuilder hist = new StringBuilder();
        for (int i = ruleLogs.size() - 1; i >= 0; i--) {
            hist.append("• ").append(ruleLogs.get(i)).append("\n");
        }
        setBottomAlignedText(ruleHistoryArea, hist.length() == 0 ? "No rules triggered yet." : hist.toString());

        // 3. Refresh sensors
        StringBuilder sensorsText = new StringBuilder();
        for (SensorDevice s : system.getSensors()) {
            sensorsText.append(s.getStatusSummary()).append("\n");
        }
        sensorCardsArea.setText(sensorsText.toString());

        // 4. Refresh energy comparison table
        Map<String, Double> comparison = system.getEnergyReportService().comparePoliciesKwh(totalWatts);
        double comfortKwh = comparison.getOrDefault("Comfort", 0.0);
        double activeKwh = system.getEnergyReportService().estimateDailyKwh(
                totalWatts, system.getHousehold().getEnergyPolicy());

        energySummaryLabel.setText(String.format(
                "Active Policy: %s   |   Active Load: %.1f W   |   Est. Daily Usage: %.3f kWh",
                system.getHousehold().getEnergyPolicy().getPolicyName(), totalWatts, activeKwh
        ));

        energyTableModel.setRowCount(0);
        for (Map.Entry<String, Double> entry : comparison.entrySet()) {
            double kwh = entry.getValue();
            double cost = system.getEnergyReportService().estimateDailyCost(kwh);
            double saved = Math.max(0.0, comfortKwh - kwh);
            energyTableModel.addRow(new Object[]{
                    entry.getKey(),
                    String.format("%.3f kWh", kwh),
                    String.format("$%.2f", cost),
                    String.format("%.3f kWh", saved)
            });
        }

        // 5. Refresh bottom alerts & activity feed (oldest at top, latest at bottom)
        List<Alert> alerts = system.getAlertService().getAlerts();
        StringBuilder feed = new StringBuilder();
        for (int i = alerts.size() - 1; i >= 0; i--) {
            feed.append(alerts.get(i).toString()).append("\n");
        }
        setBottomAlignedText(activityFeedArea, feed.toString());
    }
}