import java.util.Scanner;

public class Fan extends Device {

    private int speed;

    public Fan(String name) {
        super(name);
        this.speed = 1;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        if (speed >= 1 && speed <= 5) {
            this.speed = speed;
        }
    }

    @Override
    public void controlDevice(Scanner input) {
        System.out.println("1. Turn ON\n2. Turn OFF\n3. Set Speed (1-5)");
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> turnOn();
            case 2 -> turnOff();
            case 3 -> {
                System.out.print("Enter speed (1-5): ");
                int level = input.nextInt();
                if (level >= 1 && level <= 5) {
                    speed = level;
                    System.out.println("Speed set to " + speed);
                } else {
                    System.out.println("Invalid speed level.");
                }
            }
            default -> System.out.println("Invalid option.");
        }
    }

    @Override
    public void displayStatus() {
        System.out.println(getName() + " [Fan] - " + (isOn() ? "ON" : "OFF") + " | Speed: " + speed);
    }

    @Override
    public String toFileString() {
        return "Fan," + getName() + "," + isOn() + "," + speed;
    }
}
