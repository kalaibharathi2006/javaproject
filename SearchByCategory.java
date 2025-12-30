import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SearchByCategory {
    JFrame frame;
    JTextArea textArea;

    public SearchByCategory() {
        // 🧾 Ask for Category
        String cat = JOptionPane.showInputDialog("Enter category to search:");

        if (cat == null || cat.trim().isEmpty()) return;

        // 🏠 Frame Setup
        frame = new JFrame("Search Results - " + cat);
        frame.setSize(400, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // 🌈 Text Area Setup
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setMargin(new Insets(10, 15, 10, 15));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("=== Search Results for '" + cat + "' ==="));
        frame.add(scrollPane);

        frame.setVisible(true);

        // ⚡ Load data
        loadIssues(cat);
    }

    void loadIssues(String cat) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues WHERE category LIKE ? ORDER BY priority DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + cat + "%");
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
                sb.append("No issues found for category: ").append(cat);
            }

            textArea.setText(sb.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error loading data: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🏁 Main for testing
    public static void main(String[] args) {
        new SearchByCategory();
    }
}
