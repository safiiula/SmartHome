import javax.swing.*;
import java.util.ArrayList;

public class DashboardFrame extends JFrame {

    private SmartHomeSystem system;
    private ArrayList<String> logs;
    private String currentUser;
    private boolean isAdmin;

    // Bound to the form
    private JPanel mainPanel;
    private JPanel sidebar;
    private JPanel contentPanel;
    private JLabel brandLabel;
    private JLabel userLabel;
    private JLabel headingLabel;
    private JLabel accessNoteLabel;
    private JLabel totalLabel;
    private JLabel onLabel;
    private JLabel lockedLabel;
    private JButton devicesBtn;
    private JButton energyBtn;
    private JButton logsBtn;
    private JButton refreshBtn;
    private JButton logoutBtn;
    private JButton lightsOffBtn;
    private JButton lockDoorsBtn;
    private JButton saveBtn;

    public DashboardFrame(SmartHomeSystem system, ArrayList<String> logs, String currentUser, boolean isAdmin) {
        this.system = system;
        this.logs = logs;
        this.currentUser = currentUser;
        this.isAdmin = isAdmin;

        setTitle("Smart Home — Dashboard (" + (isAdmin ? "Admin" : "Resident") + ")");
        setContentPane(mainPanel);
        setSize(820, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        userLabel.setText(currentUser + " (" + (isAdmin ? "Admin" : "Resident") + ")");
        accessNoteLabel.setText(isAdmin
                ? "Admin Access: full device management, control, file save/load, and logs"
                : "Resident Access: can control all devices and scenes (no add/rename/delete or file overwrite)");
        saveBtn.setEnabled(isAdmin);

        devicesBtn.addActionListener(e -> new DeviceFrame(this, system, logs, currentUser, isAdmin).setVisible(true));
        energyBtn.addActionListener(e -> new EnergyFrame(system).setVisible(true));
        logsBtn.addActionListener(e -> new LogFrame(logs).setVisible(true));
        refreshBtn.addActionListener(e -> refreshStats());
        logoutBtn.addActionListener(e -> {
            logs.add(currentUser + " logged out.");
            new LoginFrame(system, logs).setVisible(true);
            dispose();
        });

        lightsOffBtn.addActionListener(e -> {
            int count = 0;
            for (Device d : system.getDevices()) {
                if (d instanceof Light && d.isOn()) {
                    d.turnOff();
                    count++;
                }
            }
            logs.add(currentUser + " ran All Lights Off (" + count + " turned off).");
            refreshStats();
            JOptionPane.showMessageDialog(this, count + " light(s) turned OFF.");
        });

        lockDoorsBtn.addActionListener(e -> {
            int count = 0;
            for (Device d : system.getDevices()) {
                if (d instanceof DoorLock lock && !lock.isLocked()) {
                    lock.setLocked(true);
                    count++;
                }
            }
            logs.add(currentUser + " ran Lock All Doors (" + count + " locked).");
            refreshStats();
            JOptionPane.showMessageDialog(this, count + " door(s) locked.");
        });

        saveBtn.addActionListener(e -> {
            if (system.saveToFile("devices.txt")) {
                logs.add(currentUser + " saved devices to devices.txt.");
                JOptionPane.showMessageDialog(this, "Devices saved.");
            }
        });

        refreshStats();
    }

    public void refreshStats() {
        int total = system.getDevices().size();
        int onCount = 0;
        int totalDoors = 0;
        int lockedDoors = 0;

        for (Device d : system.getDevices()) {
            if (d.isOn()) {
                onCount++;
            }
            if (d instanceof DoorLock lock) {
                totalDoors++;
                if (lock.isLocked()) {
                    lockedDoors++;
                }
            }
        }

        totalLabel.setText(String.valueOf(total));
        onLabel.setText(String.valueOf(onCount));
        lockedLabel.setText(lockedDoors + " / " + totalDoors);
    }
}