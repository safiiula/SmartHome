import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class DeviceFrame extends JFrame {

    private DashboardFrame dashboard;
    private SmartHomeSystem system;
    private ArrayList<String> logs;
    private String currentUser;
    private boolean isAdmin;

    // Bound to the form
    private JPanel mainPanel;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton showAllBtn;
    private JTable table;
    private JButton addBtn;
    private JButton renameBtn;
    private JButton deleteBtn;
    private JButton saveBtn;
    private JButton loadBtn;
    private JLabel residentNote;
    private JLabel selectedLabel;
    private JPanel controlPanel;

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Name", "Type", "Status", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DeviceFrame(DashboardFrame dashboard, SmartHomeSystem system, ArrayList<String> logs,
                       String currentUser, boolean isAdmin) {
        this.dashboard = dashboard;
        this.system = system;
        this.logs = logs;
        this.currentUser = currentUser;
        this.isAdmin = isAdmin;

        setTitle("Smart Home — Devices & Control (" + (isAdmin ? "Admin" : "Resident") + ")");
        setContentPane(mainPanel);
        setSize(880, 500);
        setLocationRelativeTo(dashboard);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setModel(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateControlPanel(getSelectedDevice());
            }
        });

        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        searchBtn.addActionListener(e -> refreshTable());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        addBtn.setEnabled(isAdmin);
        renameBtn.setEnabled(isAdmin);
        deleteBtn.setEnabled(isAdmin);
        saveBtn.setEnabled(isAdmin);
        loadBtn.setEnabled(isAdmin);
        residentNote.setVisible(!isAdmin);

        addBtn.addActionListener(e -> addDevice());
        renameBtn.addActionListener(e -> renameDevice());
        deleteBtn.addActionListener(e -> deleteDevice());
        saveBtn.addActionListener(e -> {
            if (system.saveToFile("devices.txt")) {
                logs.add(currentUser + " saved devices to devices.txt.");
                JOptionPane.showMessageDialog(this, "Devices saved.");
            }
        });
        loadBtn.addActionListener(e -> {
            if (system.loadFromFile("devices.txt")) {
                logs.add(currentUser + " loaded devices from devices.txt.");
                refreshTable();
                JOptionPane.showMessageDialog(this, "Devices loaded.");
            } else {
                JOptionPane.showMessageDialog(this, "Could not load devices.txt.");
            }
        });

        refreshTable();
    }

    private void refreshTable() {
        String currentName = null;
        Device sel = getSelectedDevice();
        if (sel != null) {
            currentName = sel.getName();
        }

        String query = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        int restoreRow = -1;

        for (Device d : system.getDevices()) {
            String type = d.getClass().getSimpleName();
            if (!query.isEmpty() && !d.getName().toLowerCase().contains(query) && !type.toLowerCase().contains(query)) {
                continue;
            }
            String details = "";
            if (d instanceof Light l) details = "Brightness: " + l.getBrightness() + "%";
            else if (d instanceof Fan f) details = "Speed: " + f.getSpeed() + "/5";
            else if (d instanceof Thermostat t) details = "Temp: " + t.getTemperature() + " C";
            else if (d instanceof DoorLock dl) details = dl.isLocked() ? "Locked" : "Unlocked";

            model.addRow(new Object[]{
                    d.getName(),
                    type,
                    d.isOn() ? "ON" : "OFF",
                    details
            });
            if (d.getName().equals(currentName)) {
                restoreRow = model.getRowCount() - 1;
            }
        }
        if (restoreRow >= 0) {
            table.setRowSelectionInterval(restoreRow, restoreRow);
        } else {
            updateControlPanel(null);
        }
        dashboard.refreshStats();
    }

    private Device getSelectedDevice() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String name = (String) model.getValueAt(row, 0);
        return system.findDevice(name);
    }

    private void updateControlPanel(Device d) {
        controlPanel.removeAll();
        if (d == null) {
            selectedLabel.setText("Select a device");
            controlPanel.revalidate();
            controlPanel.repaint();
            return;
        }

        selectedLabel.setText(d.getName());

        JButton powerBtn = new JButton(d.isOn() ? "Turn OFF" : "Turn ON");
        powerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        powerBtn.addActionListener(e -> {
            if (d.isOn()) {
                d.turnOff();
                logs.add(currentUser + " turned " + d.getName() + " OFF.");
            } else {
                d.turnOn();
                logs.add(currentUser + " turned " + d.getName() + " ON.");
            }
            refreshTable();
        });
        controlPanel.add(powerBtn);
        controlPanel.add(Box.createVerticalStrut(12));

        if (d instanceof Light light) {
            JLabel lbl = new JLabel("Brightness: " + light.getBrightness() + "%");
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            JSlider slider = new JSlider(0, 100, light.getBrightness());
            slider.setAlignmentX(Component.LEFT_ALIGNMENT);
            slider.addChangeListener(e -> lbl.setText("Brightness: " + slider.getValue() + "%"));
            JButton apply = new JButton("Set Brightness");
            apply.setAlignmentX(Component.LEFT_ALIGNMENT);
            apply.addActionListener(e -> {
                light.setBrightness(slider.getValue());
                logs.add(currentUser + " set " + light.getName() + " brightness to " + light.getBrightness() + "%.");
                refreshTable();
            });
            controlPanel.add(lbl);
            controlPanel.add(slider);
            controlPanel.add(Box.createVerticalStrut(6));
            controlPanel.add(apply);
        } else if (d instanceof Fan fan) {
            JLabel lbl = new JLabel("Speed (1-5):");
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(fan.getSpeed(), 1, 5, 1));
            spinner.setMaximumSize(new Dimension(100, 26));
            spinner.setAlignmentX(Component.LEFT_ALIGNMENT);
            JButton apply = new JButton("Set Speed");
            apply.setAlignmentX(Component.LEFT_ALIGNMENT);
            apply.addActionListener(e -> {
                fan.setSpeed((Integer) spinner.getValue());
                logs.add(currentUser + " set " + fan.getName() + " speed to " + fan.getSpeed() + ".");
                refreshTable();
            });
            controlPanel.add(lbl);
            controlPanel.add(spinner);
            controlPanel.add(Box.createVerticalStrut(6));
            controlPanel.add(apply);
        } else if (d instanceof Thermostat thermo) {
            JLabel lbl = new JLabel("Temperature (16-30 C):");
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(thermo.getTemperature(), 16, 30, 1));
            spinner.setMaximumSize(new Dimension(100, 26));
            spinner.setAlignmentX(Component.LEFT_ALIGNMENT);
            JButton apply = new JButton("Set Temperature");
            apply.setAlignmentX(Component.LEFT_ALIGNMENT);
            apply.addActionListener(e -> {
                thermo.setTemperature((Integer) spinner.getValue());
                logs.add(currentUser + " set " + thermo.getName() + " temperature to " + thermo.getTemperature() + " C.");
                refreshTable();
            });
            controlPanel.add(lbl);
            controlPanel.add(spinner);
            controlPanel.add(Box.createVerticalStrut(6));
            controlPanel.add(apply);
        } else if (d instanceof DoorLock lock) {
            JLabel lbl = new JLabel("Status: " + (lock.isLocked() ? "Locked" : "Unlocked"));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            JButton toggle = new JButton(lock.isLocked() ? "Unlock Door" : "Lock Door");
            toggle.setAlignmentX(Component.LEFT_ALIGNMENT);
            toggle.addActionListener(e -> {
                lock.setLocked(!lock.isLocked());
                logs.add(currentUser + " " + (lock.isLocked() ? "locked " : "unlocked ") + lock.getName() + ".");
                refreshTable();
            });
            controlPanel.add(lbl);
            controlPanel.add(Box.createVerticalStrut(6));
            controlPanel.add(toggle);
        }

        controlPanel.revalidate();
        controlPanel.repaint();
    }

    private void addDevice() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Light", "Fan", "Thermostat", "DoorLock"});
        JTextField nameField = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Name:"));
        form.add(nameField);

        if (JOptionPane.showConfirmDialog(this, form, "Add Device", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String type = (String) typeBox.getSelectedItem();
            String name = nameField.getText().trim();
            if (system.addDevice(type, name)) {
                logs.add(currentUser + " added " + type + ": " + name);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid name or device already exists.");
            }
        }
    }

    private void renameDevice() {
        Device d = getSelectedDevice();
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Select a device first.");
            return;
        }
        String newName = JOptionPane.showInputDialog(this, "Enter new name:", d.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            if (system.findDevice(newName) != null && !newName.trim().equalsIgnoreCase(d.getName())) {
                JOptionPane.showMessageDialog(this, "A device with that name already exists.");
                return;
            }
            logs.add(currentUser + " renamed '" + d.getName() + "' to '" + newName.trim() + "'.");
            d.setName(newName);
            refreshTable();
        }
    }

    private void deleteDevice() {
        Device d = getSelectedDevice();
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Select a device first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete " + d.getName() + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            system.removeDevice(d.getName());
            logs.add(currentUser + " deleted device: " + d.getName());
            refreshTable();
        }
    }
}