import javax.swing.*;
import java.util.ArrayList;

public class MainGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartHomeSystem system = new SmartHomeSystem();
            ArrayList<String> logs = new ArrayList<>();

            // Try to load saved devices; if file doesn't exist, start with a few sample devices
            if (!system.loadFromFile("devices.txt")) {
                system.addDevice("Light", "Living Room Light");
                system.addDevice("Fan", "Ceiling Fan");
                system.addDevice("Thermostat", "Bedroom AC");
                system.addDevice("DoorLock", "Main Door");
                system.findDevice("Living Room Light").turnOn();
                logs.add("Started with 4 sample devices.");
            } else {
                logs.add("Loaded devices from devices.txt.");
            }

            LoginFrame login = new LoginFrame(system, logs);
            login.setVisible(true);
        });
    }
}
