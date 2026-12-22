import java.io.*;
import java.util.*;

public class SmartHomeSystem {

    private ArrayList<Device> devices;

    public SmartHomeSystem() {
        devices = new ArrayList<>();
    }

    public void addDevice(String type, String name) {
        switch (type.toLowerCase()) {
            case "light" -> devices.add(new Light(name));
            case "fan" -> devices.add(new Fan(name));
            case "thermostat" -> devices.add(new Thermostat(name));
            case "doorlock" -> devices.add(new DoorLock(name));
            default -> System.out.println("Unknown device type.");
        }
    }

    public void removeDevice(String name) {
        devices.removeIf(d -> d.getName().equalsIgnoreCase(name));
    }

    public void listDevices() {
        if (devices.isEmpty()) {
            System.out.println("No devices found.");
            return;
        }
        for (Device d : devices) {
            d.displayStatus();
        }
    }

    public Device findDevice(String name) {
        for (Device d : devices) {
            if (d.getName().equalsIgnoreCase(name))
                return d;
        }
        return null;
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            for (Device d : devices) {
                writer.println(d.toFileString());
            }
            System.out.println("Devices saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        devices.clear();
        try (Scanner fileScanner = new Scanner(new File(filename))) {
            while (fileScanner.hasNextLine()) {
                String[] data = fileScanner.nextLine().split(",");
                String type = data[0], name = data[1];
                boolean isOn = Boolean.parseBoolean(data[2]);
                Device device = null;
                switch (type) {
                    case "Light" -> {
                        Light l = new Light(name);
                        l.controlDevice(new Scanner(System.in));
                        l.turnOff();
                        device = l;
                    }
                    case "Fan" -> {
                        Fan f = new Fan(name);
                        f.turnOff();
                        device = f;
                    }
                    case "Thermostat" -> {
                        Thermostat t = new Thermostat(name);
                        device = t;
                    }
                    case "DoorLock" -> {
                        DoorLock d = new DoorLock(name);
                        device = d;
                    }
                }
                if (device != null && isOn) {
                    device.turnOn();
                }
                if (device != null)
                    devices.add(device);
            }
            System.out.println("Devices loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
        }
    }
}
