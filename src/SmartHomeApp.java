import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartHomeApp {

    public static void main(String[] args) {
        SmartHomeSystem system = new SmartHomeSystem();
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        do {
            System.out.println("\n--- Smart Home Controller ---");
            System.out.println("1. Add Device\n2. Remove Device\n3. List Devices\n4. Control Device");
            System.out.println("5. Save Devices\n6. Load Devices\n7. Exit");
            System.out.print("Choose option: ");
            try {
                option = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Please enter a valid number.");
                continue;
            }
            switch (option) {
                case 1 -> {
                    System.out.print("Enter device type (Light/Fan/Thermostat/DoorLock): ");
                    String type = scanner.nextLine();
                    System.out.print("Enter device name: ");
                    String name = scanner.nextLine();
                    if (system.addDevice(type, name)) {
                        System.out.println("Device added.");
                    }
                }
                case 2 -> {
                    System.out.print("Enter device name to remove: ");
                    String name = scanner.nextLine();
                    if (system.removeDevice(name)) {
                        System.out.println("Device removed.");
                    } else {
                        System.out.println("Device not found.");
                    }
                }
                case 3 -> system.listDevices();
                case 4 -> {
                    System.out.print("Enter device name to control: ");
                    String name = scanner.nextLine();
                    Device device = system.findDevice(name);
                    if (device != null) {
                        try {
                            device.controlDevice(scanner);
                        } catch (InputMismatchException e) {
                            scanner.nextLine();
                            System.out.println("Please enter a valid number.");
                        }
                    } else {
                        System.out.println("Device not found.");
                    }
                }
                case 5 -> system.saveToFile("devices.txt");
                case 6 -> system.loadFromFile("devices.txt");
                case 7 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice.");
            }
        } while (option != 7);
        scanner.close();
    }
}
