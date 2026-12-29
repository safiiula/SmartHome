import java.util.Scanner;

public class DoorLock extends Device {

    private boolean isLocked;

    public DoorLock(String name) {
        super(name);
        this.isLocked = true;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        this.isLocked = locked;
    }

    @Override
    public void controlDevice(Scanner input) {
        System.out.println("1. Lock\n2. Unlock");
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> {
                isLocked = true;
                System.out.println("Door Locked.");
            }
            case 2 -> {
                isLocked = false;
                System.out.println("Door Unlocked.");
            }
            default -> System.out.println("Invalid option.");
        }
    }

    @Override
    public void displayStatus() {
        System.out.println(getName() + " [DoorLock] - " + (isLocked ? "Locked" : "Unlocked"));
    }

    @Override
    public String toFileString() {
        return "DoorLock," + getName() + "," + isOn() + "," + isLocked;
    }
}
