import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class LogFrame extends JFrame {

    private ArrayList<String> logs;

    // Bound to the form
    private JPanel mainPanel;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton allBtn;
    private JTable table;

    private DefaultTableModel model = new DefaultTableModel(new String[]{"#", "Activity"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public LogFrame(ArrayList<String> logs) {
        this.logs = logs;

        setTitle("Smart Home — Activity Logs");
        setContentPane(mainPanel);
        setSize(620, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        table.setModel(model);
        table.setRowHeight(22);

        searchBtn.addActionListener(e -> refresh());
        allBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });

        refresh();
    }

    private void refresh() {
        String q = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (int i = logs.size() - 1; i >= 0; i--) {
            String entry = logs.get(i);
            if (q.isEmpty() || entry.toLowerCase().contains(q)) {
                model.addRow(new Object[]{i + 1, entry});
            }
        }
    }
}