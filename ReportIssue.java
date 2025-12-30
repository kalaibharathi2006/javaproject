import javax.swing.*;
import java.awt.*;
//import java.awt.event.*;
import java.sql.*;

class ReportIssue {
    JFrame frame;
    JTextField titleField, categoryField, locationField;
    JTextArea descArea;
    String username;

    public ReportIssue(String username) {
        this.username = username;

        // 🪟 Frame setup
        frame = new JFrame(" Report New Issue");
        frame.setSize(550, 550);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null); // center window
        frame.setResizable(false);

        // 🌈 Gradient background
        JPanel background = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 102, 255),
                        0, getHeight(), new Color(102, 204, 255));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new GridBagLayout());

        // 🎴 Card-style white panel with drop shadow
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            }
        };
        card.setPreferredSize(new Dimension(420, 430));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20),
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1)
        ));

        // 🎯 Layout config
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        // 🧾 Header
        JLabel titleLabel = new JLabel(" Report a New Issue", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        card.add(titleLabel, gbc);

        // Input fields
        gbc.gridwidth = 1;
        gbc.gridy++;
        JLabel lblTitle = new JLabel("Title:");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblTitle, gbc);

        gbc.gridx = 1;
        titleField = new JTextField(15);
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblCategory, gbc);

        gbc.gridx = 1;
        categoryField = new JTextField();
        categoryField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(categoryField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblLocation = new JLabel("Location:");
        lblLocation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblLocation, gbc);

        gbc.gridx = 1;
        locationField = new JTextField();
        locationField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(locationField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblDesc = new JLabel("Description:");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblDesc, gbc);

        gbc.gridx = 1;
        descArea = new JTextArea(4, 15);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(descArea);
        card.add(scrollPane, gbc);

        // 🟢 Submit button
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitBtn = new JButton(" Submit Issue");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        submitBtn.setBackground(new Color(0, 153, 76));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        submitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // ✨ Hover effect
        submitBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                submitBtn.setBackground(new Color(0, 180, 90));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                submitBtn.setBackground(new Color(0, 153, 76));
            }
        });

        card.add(submitBtn, gbc);

        // ✅ Submit action
        submitBtn.addActionListener(e -> submitIssue());

        // Add everything
        background.add(card);
        frame.add(background);
        frame.setVisible(true);
    }

    void submitIssue() {
        String title = titleField.getText().trim();
        String category = categoryField.getText().trim();
        String location = locationField.getText().trim();
        String desc = descArea.getText().trim();

        if (title.isEmpty() || category.isEmpty() || location.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "⚠ Please fill all fields!", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int priority;
        switch (category.toLowerCase()) {
            case "water" -> priority = 5;
            case "electricity" -> priority = 4;
            case "waste" -> priority = 3;
            case "road" -> priority = 2;
            default -> priority = 1;
        }

        try (Connection con = DBConnection.getConnection()) {
            String insert = "INSERT INTO issues (title, description, location, category, priority, status, created_by) VALUES (?, ?, ?, ?, ?, 'Pending', ?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setString(1, title);
            ps.setString(2, desc);
            ps.setString(3, location);
            ps.setString(4, category);
            ps.setInt(5, priority);
            ps.setString(6, username);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(frame, " Issue reported successfully!");
            frame.dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, " Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new ReportIssue("Citizen123");
    }
}
