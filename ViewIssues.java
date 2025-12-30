import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ViewIssues {
    JFrame frame;
    JTextArea textArea;

    public ViewIssues() {
        // 🏠 Frame Setup
        frame = new JFrame("All Reported Issues");
        frame.setSize(400, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // 🌈 Text Area
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setMargin(new Insets(10, 15, 10, 15));

        // 📜 Scroll Pane with Border
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("=== All Reported Issues ==="));
        frame.add(scrollPane);

        // 🌟 Frame visible
        frame.setVisible(true);

        // ⚡ Load data
        loadIssues();
    }

    void loadIssues() {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues ORDER BY priority DESC";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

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
                sb.append("No issues found.");
            }

            textArea.setText(sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error loading issues: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🏁 Main for testing
    public static void main(String[] args) {
        new ViewIssues();
    }
}
