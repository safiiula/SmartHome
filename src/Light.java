import java.util.Scanner;

public class Light extends Device {

    private int brightness;

    public Light(String name) {
        super(name);
        this.brightness = 50;
    }

    public int getBrightness() {
        return brightness;
    }

    public void setBrightness(int brightness) {
        if (brightness >= 0 && brightness <= 100) {
            this.brightness = brightness;
        }
    }

    @Override
    public void controlDevice(Scanner input) {
        System.out.println("1. Turn ON\n2. Turn OFF\n3. Set Brightness");
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> turnOn();
            case 2 -> turnOff();
            case 3 -> {
                System.out.print("Enter brightness (0-100): ");
                int level = input.nextInt();
                if (level >= 0 && level <= 100) {
                    brightness = level;
                    System.out.println("Brightness set to " + brightness);
                } else {
                    System.out.println("Invalid brightness level.");
                }
            }
            default -> System.out.println("Invalid option.");
        }
    }

    @Override
    public void displayStatus() {
        System.out.println(getName() + " [Light] - " + (isOn() ? "ON" : "OFF") + " | Brightness: " + brightness);
    }

    @Override
    public String toFileString() {
        return "Light," + getName() + "," + isOn() + "," + brightness;
    }
}
