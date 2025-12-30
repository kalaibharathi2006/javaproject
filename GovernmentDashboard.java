import javax.swing.*;   // JFrame, JButton, JTextField, JOptionPane
import java.awt.*;      // GridLayout, Color, Font
import java.sql.*;      // JDBC classes

class GovernmentDashboard {
    JFrame frame;

    public GovernmentDashboard() {
        frame = new JFrame(" Government Dashboard");
        frame.setSize(500, 450);
        frame.setLayout(new GridLayout(4, 1, 10, 10)); // 4 rows now (added Logout)
        frame.getContentPane().setBackground(new Color(240, 248, 255)); // light blue background

        JButton viewAllBtn = new JButton("View All Issues");
        JButton viewByDistrictBtn = new JButton("View Issues by District");
        JButton resolveBtn = new JButton("Mark Issue as Resolved");
        JButton logoutBtn = new JButton("Logout"); // 🔘 new logout button

        // 🎨 Button styling
        JButton[] buttons = {viewAllBtn, viewByDistrictBtn, resolveBtn, logoutBtn};
        for (JButton btn : buttons) {
            btn.setBackground(new Color(0, 102, 204));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            frame.add(btn);
        }

        // 🖱️ Button actions
        viewAllBtn.addActionListener(e -> openViewAllIssues()); // ✅ open full window
        viewByDistrictBtn.addActionListener(e -> openViewByDistrict()); // ✅ scrollable window
        resolveBtn.addActionListener(e -> markResolved());
        logoutBtn.addActionListener(e -> logout()); // ✅ logout action

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------------- View All Issues (opens full window) ----------------
    void openViewAllIssues() {
        new ViewIssues(); // ✅ opens scrollable separate window
    }

    // ---------------- View Issues by District (opens scrollable window) ----------------
    void openViewByDistrict() {
        String district = JOptionPane.showInputDialog(frame, "Enter district/location:");
        if (district == null || district.trim().isEmpty()) return;

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues WHERE location LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + district + "%");
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            boolean found = false;

            while (rs.next()) {
                found = true;
                sb.append("ID: ").append(rs.getInt("id")).append("\n");
                sb.append("Title: ").append(rs.getString("title")).append("\n");
                sb.append("Location: ").append(rs.getString("location")).append("\n");
                sb.append("Category: ").append(rs.getString("category")).append("\n");
                sb.append("Priority: ").append(rs.getInt("priority")).append("\n");
                sb.append("Status: ").append(rs.getString("status")).append("\n");
                sb.append("Created By: ").append(rs.getString("created_by")).append("\n");
                sb.append("--------------------------------------\n\n");
            }

            if (!found) {
                JOptionPane.showMessageDialog(frame, "⚠ No issues found in " + district);
                return;
            }

            // 🧾 Create scrollable text area like ViewIssues
            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            textArea.setMargin(new Insets(10, 15, 10, 15));
            textArea.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // ✅ same cursor

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(BorderFactory.createTitledBorder("=== Issues in " + district + " ==="));

            // 🪟 Create new frame
            JFrame districtFrame = new JFrame("District Issues - " + district);
            districtFrame.setSize(400, 600);
            districtFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            districtFrame.setLocationRelativeTo(frame);
            districtFrame.add(scrollPane);
            districtFrame.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Mark Issue as Resolved ----------------
    void markResolved() {
        String idStr = JOptionPane.showInputDialog(frame, "Enter Issue ID to mark as resolved:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        try {
            int id = Integer.parseInt(idStr);
            try (Connection con = DBConnection.getConnection()) {
                String update = "UPDATE issues SET status='Resolved' WHERE id=?";
                PreparedStatement ps = con.prepareStatement(update);
                ps.setInt(1, id);
                int rows = ps.executeUpdate();

                if (rows > 0)
                    JOptionPane.showMessageDialog(frame, "✅ Issue ID " + id + " marked as resolved!");
                else
                    JOptionPane.showMessageDialog(frame, "⚠ No issue found with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "⚠ Please enter a valid number!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error: " + e.getMessage());
        }
    }

    // ---------------- Logout ----------------
    void logout() {
        int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            frame.dispose(); // close current dashboard
            JOptionPane.showMessageDialog(null, "✅ You have been logged out successfully!");
            new CivicPortalUI(); // 👈 redirect back to login page
        }
    }

    // ---------------- Main ----------------
    public static void main(String[] args) {
        new GovernmentDashboard();
    }
}
