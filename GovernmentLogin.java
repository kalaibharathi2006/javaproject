import javax.swing.*;
import java.awt.*;
//import java.awt.event.*;

public class GovernmentLogin {
    JFrame frame;
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginBtn;

    final String GOVT_USER = "govt";
    final String GOVT_PASS = "govt123";

    public GovernmentLogin() {
        frame = new JFrame("Government Login");
        frame.setSize(400, 200);
        frame.setLayout(new GridLayout(3, 2, 10, 10));

        frame.add(new JLabel("Username:"));
        usernameField = new JTextField();
        frame.add(usernameField);

        frame.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        frame.add(passwordField);

        loginBtn = new JButton("Login");
        frame.add(new JLabel()); // empty label for spacing
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> login());

        frame.setVisible(true);
    }

    void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.equals(GOVT_USER) && password.equals(GOVT_PASS)) {
            JOptionPane.showMessageDialog(frame, "🏛️ Welcome Government Official!");
            new GovernmentDashboard();
            frame.dispose();
        } else {
            JOptionPane.showMessageDialog(frame, "❌ Invalid credentials!");
        }
    }

    public static void main(String[] args) {
        new GovernmentLogin();
    }
}
