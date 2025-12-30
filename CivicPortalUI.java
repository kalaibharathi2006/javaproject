import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class CivicPortalUI {
    JFrame frame;
    JTextField citizenUsername, citizenMobile;
    JPasswordField citizenPassword;
    JButton registerBtn, citizenLoginBtn;
    JTextField govtUsername;
    JPasswordField govtPassword;
    JButton govtLoginBtn;

    public CivicPortalUI() {
        frame = new JFrame(" Civic Engagement Portal");
        frame.setSize(850, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // ---------------- Header ----------------
        JLabel title = new JLabel("Civic Engagement Portal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setOpaque(true);
        title.setBackground(new Color(0, 102, 204));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        frame.add(title, BorderLayout.NORTH);

        // ---------------- Background Panel ----------------
        JPanel backgroundPanel = new GradientPanel(new Color(0, 180, 219), new Color(0, 131, 176));
        backgroundPanel.setLayout(new GridBagLayout());
        frame.add(backgroundPanel, BorderLayout.CENTER);

        // ---------------- Main Card ----------------
        JPanel mainCard = new JPanel(new GridLayout(1, 2, 25, 10)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        mainCard.setPreferredSize(new Dimension(750, 300));
        mainCard.setOpaque(false);
        mainCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ---------------- Citizen Panel ----------------
        JPanel citizenPanel = new GradientPanel(new Color(0, 200, 83), new Color(0, 230, 118));
        citizenPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                "Citizen", 0, 0, new Font("Segoe UI", Font.BOLD, 16), Color.WHITE));
        citizenPanel.setLayout(new GridLayout(6, 2, 8, 10));
        citizenPanel.setOpaque(false);

        JLabel cu = new JLabel("Username:");
        JLabel cp = new JLabel("Password:");
        JLabel cm = new JLabel("Mobile:");
        for (JLabel lbl : new JLabel[]{cu, cp, cm}) {
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        citizenUsername = new JTextField();
        citizenPassword = new JPasswordField();
        citizenMobile = new JTextField();
        styleTextField(citizenUsername);
        styleTextField(citizenPassword);
        styleTextField(citizenMobile);

        registerBtn = new JButton("Register Citizen");
        styleButton(registerBtn, new Color(0, 150, 136));

        citizenLoginBtn = new JButton("Citizen Login");
        styleButton(citizenLoginBtn, new Color(0, 188, 212));
        citizenLoginBtn.setVisible(false);

        citizenPanel.add(cu); citizenPanel.add(citizenUsername);
        citizenPanel.add(cp); citizenPanel.add(citizenPassword);
        citizenPanel.add(cm); citizenPanel.add(citizenMobile);
        citizenPanel.add(registerBtn);
        citizenPanel.add(citizenLoginBtn);

        // ---------------- Government Panel ----------------
        JPanel govtPanel = new GradientPanel(new Color(63, 81, 181), new Color(92, 107, 192));
        govtPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                "Government", 0, 0, new Font("Segoe UI", Font.BOLD, 16), Color.WHITE));
        govtPanel.setLayout(new GridLayout(4, 2, 8, 10));
        govtPanel.setOpaque(false);

        JLabel gu = new JLabel("Username:");
        JLabel gp = new JLabel("Password:");
        for (JLabel lbl : new JLabel[]{gu, gp}) {
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        govtUsername = new JTextField();
        govtPassword = new JPasswordField();
        styleTextField(govtUsername);
        styleTextField(govtPassword);

        govtLoginBtn = new JButton("Login");
        styleButton(govtLoginBtn, new Color(33, 150, 243));

        govtPanel.add(gu); govtPanel.add(govtUsername);
        govtPanel.add(gp); govtPanel.add(govtPassword);
        govtPanel.add(new JLabel("")); govtPanel.add(govtLoginBtn);

        mainCard.add(citizenPanel);
        mainCard.add(govtPanel);

        // Add mainCard in center
        backgroundPanel.add(mainCard, new GridBagConstraints());

        // ---------------- Button Actions ----------------
        registerBtn.addActionListener(e -> registerCitizen());
        citizenLoginBtn.addActionListener(e -> citizenLogin());
        govtLoginBtn.addActionListener(e -> governmentLogin());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------------- Style Helpers ----------------
    void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        field.setBackground(new Color(255, 255, 255, 230));
    }

    void styleButton(JButton btn, Color baseColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(baseColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ---------------- Gradient Panel ----------------
    class GradientPanel extends JPanel {
        Color color1, color2;
        GradientPanel(Color c1, Color c2) { this.color1 = c1; this.color2 = c2; }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // ------------------- Citizen Registration -------------------
    void registerCitizen() {
        String username = citizenUsername.getText();
        String password = new String(citizenPassword.getPassword());
        String mobile = citizenMobile.getText();

        if (!mobile.matches("^[6-9]\\d{9}$")) {
            JOptionPane.showMessageDialog(frame, "❌ Invalid mobile number!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String check = "SELECT * FROM citizens WHERE mobile=?";
            PreparedStatement cs = con.prepareStatement(check);
            cs.setString(1, mobile);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(frame, "⚠ Already registered!");
                return;
            }

            String insert = "INSERT INTO citizens (username, password, mobile) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, mobile);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(frame, "✅ Registration successful! Now click Citizen Login.");
            citizenLoginBtn.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- Citizen Login -------------------
    void citizenLogin() {
        String username = citizenUsername.getText();
        String password = new String(citizenPassword.getPassword());
        String mobile = citizenMobile.getText();

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM citizens WHERE username=? AND password=? AND mobile=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, mobile);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(frame, "👋 Welcome, " + username + "!");
                new CitizenDashboard(username);
                frame.dispose();
            } else {
                JOptionPane.showMessageDialog(frame, "❌ Invalid credentials!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- Government Login -------------------
    void governmentLogin() {
        String username = govtUsername.getText();
        String password = new String(govtPassword.getPassword());

        if (username.equals("govt") && password.equals("govt123")) {
            JOptionPane.showMessageDialog(frame, "🏛️ Welcome Government Official!");
            new GovernmentDashboard();
            frame.dispose();
        } else {
            JOptionPane.showMessageDialog(frame, "❌ Invalid government credentials!");
        }
    }

    public static void main(String[] args) {
        new CivicPortalUI();
    }
}
