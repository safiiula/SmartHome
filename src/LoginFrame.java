import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class LoginFrame extends JFrame {

    private static final String RESIDENTS_FILE = "residents.txt";

    private SmartHomeSystem system;
    private ArrayList<String> logs;
    private ArrayList<String> residents; // stores "username,password"

    // Bound to the form
    private JPanel mainPanel;
    private JLabel titleLabel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPassCheck;
    private JLabel messageLabel;
    private JButton residentSignInBtn;
    private JButton adminSignInBtn;
    private JButton signUpBtn;

    public LoginFrame(SmartHomeSystem system, ArrayList<String> logs) {
        this.system = system;
        this.logs = logs;
        this.residents = new ArrayList<>();
        loadResidents();

        setTitle("Smart Home — Login");
        setContentPane(mainPanel);
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        char defaultEcho = passwordField.getEchoChar();
        showPassCheck.addActionListener(e ->
                passwordField.setEchoChar(showPassCheck.isSelected() ? (char) 0 : defaultEcho));

        residentSignInBtn.addActionListener(e -> signInAsResident());
        adminSignInBtn.addActionListener(e -> signInAsAdmin());
        signUpBtn.addActionListener(e -> openSignUpDialog());
        getRootPane().setDefaultButton(residentSignInBtn);
    }

    private void signInAsResident() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            messageLabel.setText("Enter username and password.");
            return;
        }

        for (String entry : residents) {
            String[] parts = entry.split(",", 2);
            if (parts.length == 2 && parts[0].equalsIgnoreCase(user) && parts[1].equals(pass)) {
                logs.add("Resident '" + parts[0] + "' logged in.");
                new DashboardFrame(system, logs, parts[0], false).setVisible(true);
                dispose();
                return;
            }
        }
        messageLabel.setText("Resident account not found or wrong password.");
        passwordField.setText("");
    }

    private void signInAsAdmin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.equals("admin") && pass.equals("1234")) {
            logs.add("Admin '" + user + "' logged in.");
            new DashboardFrame(system, logs, user, true).setVisible(true);
            dispose();
        } else {
            messageLabel.setText("Invalid admin credentials.");
            passwordField.setText("");
        }
    }

    private void openSignUpDialog() {
        JTextField newUserField = new JTextField(15);
        JPasswordField newPassField = new JPasswordField(15);
        JPasswordField confirmPassField = new JPasswordField(15);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("New Username:"));
        form.add(newUserField);
        form.add(new JLabel("Password:"));
        form.add(newPassField);
        form.add(new JLabel("Confirm Password:"));
        form.add(confirmPassField);

        int result = JOptionPane.showConfirmDialog(this, form, "Create Resident Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newUser = newUserField.getText().trim();
        String newPass = new String(newPassField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());

        if (newUser.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.");
            return;
        }
        if (newUser.contains(",")) {
            JOptionPane.showMessageDialog(this, "Username cannot contain commas.");
            return;
        }
        if (newUser.equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(this, "Cannot use 'admin' as a resident username.");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }
        if (residentExists(newUser)) {
            JOptionPane.showMessageDialog(this, "That username already exists.");
            return;
        }

        residents.add(newUser + "," + newPass);
        saveResidents();
        logs.add("New resident account created: '" + newUser + "'.");
        usernameField.setText(newUser);
        passwordField.setText("");
        messageLabel.setForeground(new Color(22, 120, 50));
        messageLabel.setText("Account created! Click Sign In.");
    }

    private boolean residentExists(String username) {
        for (String entry : residents) {
            String[] parts = entry.split(",", 2);
            if (parts.length == 2 && parts[0].equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    private void loadResidents() {
        residents.clear();
        File file = new File(RESIDENTS_FILE);
        if (!file.exists()) {
            // Add one default resident account
            residents.add("resident,1234");
            saveResidents();
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (!line.isEmpty() && line.contains(",")) {
                    residents.add(line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not load residents file.");
        }
    }

    private void saveResidents() {
        try (PrintWriter writer = new PrintWriter(RESIDENTS_FILE)) {
            for (String entry : residents) {
                writer.println(entry);
            }
        } catch (IOException e) {
            System.out.println("Could not save residents file.");
        }
    }
}