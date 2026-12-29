import java.io.*;
import java.util.*;

public class SmartHomeSystem {

    private ArrayList<Device> devices;

    public SmartHomeSystem() {
        devices = new ArrayList<>();
    }

    public ArrayList<Device> getDevices() {
        return devices;
    }

    public boolean addDevice(String type, String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Device name cannot be empty.");
            return false;
        }
        if (findDevice(name) != null) {
            System.out.println("Device already exists.");
            return false;
        }
        switch (type.toLowerCase()) {
            case "light" -> devices.add(new Light(name.trim()));
            case "fan" -> devices.add(new Fan(name.trim()));
            case "thermostat" -> devices.add(new Thermostat(name.trim()));
            case "doorlock" -> devices.add(new DoorLock(name.trim()));
            default -> {
                System.out.println("Unknown device type.");
                return false;
            }
        }
        return true;
    }

    public boolean removeDevice(String name) {
        return devices.removeIf(d -> d.getName().equalsIgnoreCase(name));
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
            if (d.getName().equalsIgnoreCase(name.trim()))
                return d;
        }
        return null;
    }

    public boolean saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            for (Device d : devices) {
                writer.println(d.toFileString());
            }
            System.out.println("Devices saved successfully.");
            return true;
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
            return false;
        }
    }

    public boolean loadFromFile(String filename) {
        ArrayList<Device> loaded = new ArrayList<>();
        try (Scanner fileScanner = new Scanner(new File(filename))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");
                if (data.length < 4) {
                    continue;
                }
                String type = data[0].trim();
                String name = data[1].trim();
                boolean isOn = Boolean.parseBoolean(data[2].trim());
                String extra = data[3].trim();

                Device device = null;
                switch (type) {
                    case "Light" -> {
                        Light l = new Light(name);
                        l.setBrightness(Integer.parseInt(extra));
                        device = l;
                    }
                    case "Fan" -> {
                        Fan f = new Fan(name);
                        f.setSpeed(Integer.parseInt(extra));
                        device = f;
                    }
                    case "Thermostat" -> {
                        Thermostat t = new Thermostat(name);
                        t.setTemperature(Integer.parseInt(extra));
                        device = t;
                    }
                    case "DoorLock" -> {
                        DoorLock d = new DoorLock(name);
                        d.setLocked(Boolean.parseBoolean(extra));
                        device = d;
                    }
                }
                if (device != null && isOn) {
                    device.turnOn();
                }
                if (device != null) {
                    loaded.add(device);
                }
            }
            devices.clear();
            devices.addAll(loaded);
            System.out.println("Devices loaded successfully.");
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
            return false;
        } catch (NumberFormatException e) {
            System.out.println("Error reading saved values: " + e.getMessage());
            return false;
        }
    }
}
