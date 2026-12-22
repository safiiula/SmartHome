import java.util.Scanner;

public class Thermostat extends Device {

    private int temperature;

    public Thermostat(String name) {
        super(name);
        this.temperature = 22;
    }

    @Override
    public void controlDevice(Scanner input) {
        System.out.println("1. Turn ON\n2. Turn OFF\n3. Set Temperature");
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> turnOn();
            case 2 -> turnOff();
            case 3 -> {
                System.out.print("Enter temperature (16-30): ");
                int temp = input.nextInt();
                if (temp >= 16 && temp <= 30) {
                    temperature = temp;
                    System.out.println("Temperature set to " + temperature);
                } else {
                    System.out.println("Invalid temperature.");
                }
            }
            default -> System.out.println("Invalid option.");
        }
    }

    @Override
    public void displayStatus() {
        System.out.println(getName() + " [Thermostat] - " + (isOn() ? "ON" : "OFF") + " | Temp: " + temperature);
    }

    @Override
    public String toFileString() {
        return "Thermostat," + getName() + "," + isOn() + "," + temperature;
    }
}
