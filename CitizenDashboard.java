import javax.swing.*;
import java.awt.*;

class CitizenDashboard {
    JFrame frame;
    String username;

    public CitizenDashboard(String username) {
        this.username = username;

        // 🏠 Frame Setup
        frame = new JFrame(" Citizen Dashboard - " + username);
        frame.setSize(500, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // 🌈 Background Panel (light blue like Govt)
        JPanel background = new JPanel();
        background.setBackground(new Color(240, 248, 255)); // same soft blue
        background.setLayout(new GridBagLayout()); // center buttons

        // 🎯 Center Panel (buttons stacked neatly)
        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 15, 15)); // 4 buttons now
        centerPanel.setOpaque(false); // transparent background

        // 🧩 Buttons
        JButton reportBtn = new JButton(" Report New Issue");
        JButton viewBtn = new JButton(" View All Issues");
        JButton searchBtn = new JButton(" Search by Category");
        JButton logoutBtn = new JButton(" Logout");

        // ✨ Button Styling
        JButton[] mainButtons = {reportBtn, viewBtn, searchBtn};
        for (JButton btn : mainButtons) {
            btn.setBackground(new Color(0, 102, 204)); // deep blue
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            centerPanel.add(btn);
        }

        // 🔴 Logout Button Styling
        logoutBtn.setBackground(new Color(220, 53, 69)); // red
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        centerPanel.add(logoutBtn);

        // 🖱️ Button Actions
        //reportBtn.addActionListener(e -> new ReportIssue(username));
        reportBtn.addActionListener(e -> new ReportIssue(username));

        viewBtn.addActionListener(e -> new ViewIssues());
        searchBtn.addActionListener(e -> new SearchByCategory());
        logoutBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(frame, "Are you sure you want to logout?", "Logout",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                frame.dispose();
                new CivicPortalUI(); // redirect to login/home (change if needed)
            }
        });

        // 📦 Add components
        background.add(centerPanel);
        frame.add(background);

        frame.setVisible(true);
    }

    // 🏁 Main for testing
    public static void main(String[] args) {
        new CitizenDashboard("DemoUser"); // ✅ Pass username here
    }
}
