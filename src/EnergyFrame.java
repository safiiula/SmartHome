import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EnergyFrame extends JFrame {

    private SmartHomeSystem system;

    // Bound to the form
    private JPanel mainPanel;
    private JTextField hoursField;
    private JTextField rateField;
    private JButton calcBtn;
    private JTable table;
    private JLabel totalLabel;

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Device", "Type", "State", "Watts", "Daily kWh", "Daily Cost (PKR)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public EnergyFrame(SmartHomeSystem system) {
        this.system = system;

        setTitle("Smart Home — Energy Monitor");
        setContentPane(mainPanel);
        setSize(720, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setModel(model);
        table.setRowHeight(23);

        calcBtn.addActionListener(e -> calculate());

        calculate();
    }

    private void calculate() {
        double hours;
        double rate;
        try {
            hours = Double.parseDouble(hoursField.getText().trim());
            rate = Double.parseDouble(rateField.getText().trim());
            if (hours < 0 || rate < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter valid positive numbers.");
            return;
        }

        model.setRowCount(0);
        double totalKwh = 0;
        double totalCost = 0;

        for (Device d : system.getDevices()) {
            double watts = 15;
            if (d instanceof Fan) watts = 75;
            else if (d instanceof Thermostat) watts = 1500;
            else if (d instanceof DoorLock) watts = 5;

            double kwh = d.isOn() ? (watts * hours) / 1000.0 : 0;
            double cost = kwh * rate;
            totalKwh += kwh;
            totalCost += cost;

            model.addRow(new Object[]{
                    d.getName(),
                    d.getClass().getSimpleName(),
                    d.isOn() ? "ON" : "OFF",
                    watts + " W",
                    String.format("%.3f", kwh),
                    String.format("%.2f", cost)
            });
        }

        totalLabel.setText(String.format("Total Daily: %.3f kWh   |   Est. Daily Cost: PKR %.2f", totalKwh, totalCost));
    }
}