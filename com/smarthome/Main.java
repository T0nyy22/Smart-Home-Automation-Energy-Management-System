package com.smarthome;

import com.smarthome.controller.SmartHomeSystem;
import com.smarthome.ui.MainDashboardFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartHomeSystem system = new SmartHomeSystem();
            MainDashboardFrame frame = new MainDashboardFrame(system);
            frame.setVisible(true);
        });
    }
}