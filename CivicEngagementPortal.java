import java.util.*;
import java.sql.*;

// -------------------- Issue Class --------------------
class Issue {
    int id;
    String title;
    String description;
    String location;
    String category;
    int priority;
    String status;
    String createdBy;

    Issue(int id, String title, String description, String location, String category, String createdBy) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.category = category;
        this.createdBy = createdBy;
        this.status = "Pending";
        this.priority = setPriority(category);
    }

    private int setPriority(String category) {
        switch (category.toLowerCase()) {
            case "water": return 5;
            case "electricity": return 4;
            case "waste": return 3;
            case "road": return 2;
            default: return 1;
        }
    }
}

// -------------------- Citizen Class --------------------
class Citizen {
    String username;
    String password;
    String mobile;

    Citizen(String username, String password, String mobile) {
        this.username = username;
        this.password = password;
        this.mobile = mobile;
    }
}

// -------------------- Database Connection --------------------
class DBConnection {
    static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/civic_portal", "root", "");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

// -------------------- Main Portal --------------------
public class CivicEngagementPortal {
    static Scanner sc = new Scanner(System.in);
    static final String GOVT_USER = "govt";
    static final String GOVT_PASS = "govt123";

    public static void main(String[] args) {
        Connection con = DBConnection.getConnection();
        if (con != null)
            System.out.println("✅ Database connected successfully!");
        else
            System.out.println("❌ Database connection failed!");

        while (true) {
            System.out.println("\n=== 🇮🇳 CIVIC ENGAGEMENT PORTAL ===");
            System.out.println("1️⃣  Citizen Register");
            System.out.println("2️⃣  Citizen Login");
            System.out.println("3️⃣  Government Login");
            System.out.println("0️⃣  Exit");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> registerCitizen();
                case 2 -> citizenLogin();
                case 3 -> governmentLogin();
                case 0 -> {
                    System.out.println("👋 Thank you!");
                    return;
                }
                default -> System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ---------------- Citizen Registration ----------------
    static void registerCitizen() {
        System.out.print("Enter Username: ");
        String name = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();
        System.out.print("Enter Mobile Number: ");
        String mobile = sc.nextLine();

        if (!mobile.matches("^[6-9]\\d{9}$")) {
            System.out.println("❌ Invalid mobile number!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String check = "SELECT * FROM citizens WHERE mobile=?";
            PreparedStatement cs = con.prepareStatement(check);
            cs.setString(1, mobile);
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                System.out.println("⚠ Already registered!");
                return;
            }

            String insert = "INSERT INTO citizens (username, password, mobile) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setString(1, name);
            ps.setString(2, pass);
            ps.setString(3, mobile);
            ps.executeUpdate();
            System.out.println("✅ Registration successful!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- Citizen Login ----------------
    static void citizenLogin() {
        System.out.print("Enter Username: ");
        String name = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();
        System.out.print("Enter Mobile Number: ");
        String mobile = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM citizens WHERE username=? AND password=? AND mobile=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, pass);
            ps.setString(3, mobile);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("👋 Welcome, " + name + "!");
                Citizen c = new Citizen(name, pass, mobile);
                citizenMenu(c);
            } else {
                System.out.println("❌ Invalid credentials!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- Citizen Menu ----------------
    static void citizenMenu(Citizen user) {
        while (true) {
            System.out.println("\n--- Citizen Dashboard ---");
            System.out.println("1. Report New Issue");
            System.out.println("2. View All Issues");
            System.out.println("3. Search by Category");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> reportIssue(user);
                case 2 -> viewIssues();
                case 3 -> searchByCategory();
                case 0 -> {
                    System.out.println("👋 Logged out.");
                    return;
                }
                default -> System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ---------------- Report Issue ----------------
    static void reportIssue(Citizen user) {
        System.out.print("Enter category (Water/Electricity/Waste/Road): ");
        String cat = sc.nextLine();
        System.out.print("Enter title: ");
        String title = sc.nextLine();
        System.out.print("Enter description: ");
        String desc = sc.nextLine();
        System.out.print("Enter location (District): ");
        String loc = sc.nextLine();

        Issue issue = new Issue(0, title, desc, loc, cat, user.username);

        try (Connection con = DBConnection.getConnection()) {
            String insert = "INSERT INTO issues (title, description, location, category, priority, status, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setString(1, issue.title);
            ps.setString(2, issue.description);
            ps.setString(3, issue.location);
            ps.setString(4, issue.category);
            ps.setInt(5, issue.priority);
            ps.setString(6, issue.status);
            ps.setString(7, issue.createdBy);
            ps.executeUpdate();
            System.out.println("✅ Issue reported successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- View All Issues ----------------
    static void viewIssues() {
        class IssueView {
            int id, priority;
            String title, location, category, description, createdBy, status;
            IssueView(int id, String title, String desc, String loc, String cat, int p, String s, String c) {
                this.id = id; this.title = title; this.description = desc; this.location = loc;
                this.category = cat; this.priority = p; this.status = s; this.createdBy = c;
            }
        }

        PriorityQueue<IssueView> pq = new PriorityQueue<>((a, b) -> b.priority - a.priority);

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                IssueView iv = new IssueView(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("location"),
                    rs.getString("category"),
                    rs.getInt("priority"),
                    rs.getString("status"),
                    rs.getString("created_by")
                );
                pq.add(iv);
            }

            if (pq.isEmpty()) {
                System.out.println("No issues found!");
                return;
            }

            while (!pq.isEmpty()) {
                IssueView iv = pq.poll();
                System.out.println("\n🆔 ID: " + iv.id);
                System.out.println("📌 Title: " + iv.title);
                System.out.println("📍 Location: " + iv.location);
                System.out.println("📂 Category: " + iv.category);
                System.out.println("🔺 Priority: " + iv.priority);
                System.out.println("🗒 Description: " + iv.description);
                System.out.println("👤 Created by: " + iv.createdBy);
                System.out.println("🚦 Status: " + iv.status);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- Search by Category ----------------
    static void searchByCategory() {
        System.out.print("Enter category to search: ");
        String cat = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues WHERE category LIKE ? ORDER BY priority DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + cat + "%");
            ResultSet rs = ps.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("No issues found for this category.");
                return;
            }

            while (rs.next()) {
                System.out.println("\n🆔 ID: " + rs.getInt("id"));
                System.out.println("📌 Title: " + rs.getString("title"));
                System.out.println("📍 Location: " + rs.getString("location"));
                System.out.println("📂 Category: " + rs.getString("category"));
                System.out.println("🔺 Priority: " + rs.getInt("priority"));
                System.out.println("🗒 Description: " + rs.getString("description"));
                System.out.println("👤 Created by: " + rs.getString("created_by"));
                System.out.println("🚦 Status: " + rs.getString("status"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- Government Login ----------------
    static void governmentLogin() {
        System.out.print("Government Username: ");
        String u = sc.nextLine();
        System.out.print("Government Password: ");
        String p = sc.nextLine();

        if (u.equals(GOVT_USER) && p.equals(GOVT_PASS)) {
            System.out.println("🏛️ Welcome Government Official!");
            governmentMenu();
        } else {
            System.out.println("❌ Invalid credentials!");
        }
    }

    // ---------------- Government Menu ----------------
    static void governmentMenu() {
        while (true) {
            System.out.println("\n--- Government Dashboard ---");
            System.out.println("1. View All Issues");
            System.out.println("2. View Issues by District");
            System.out.println("3. Mark Issue as Resolved");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> viewIssues();
                case 2 -> viewIssuesByDistrict();
                case 3 -> resolveIssue();
                case 0 -> {
                    System.out.println("👋 Logged out.");
                    return;
                }
                default -> System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ---------------- View Issues by District ----------------
    static void viewIssuesByDistrict() {
        System.out.print("Enter district/location to view issues: ");
        String district = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT * FROM issues WHERE location LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + district + "%");
            ResultSet rs = ps.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("⚠ No issues found for district: " + district);
                return;
            }

            System.out.println("\n=== 🏙 Issues for District: " + district + " ===");
            while (rs.next()) {
                System.out.println("\n🆔 ID: " + rs.getInt("id"));
                System.out.println("📌 Title: " + rs.getString("title"));
                System.out.println("📍 Location: " + rs.getString("location"));
                System.out.println("📂 Category: " + rs.getString("category"));
                System.out.println("🔺 Priority: " + rs.getInt("priority"));
                System.out.println("🗒 Description: " + rs.getString("description"));
                System.out.println("👤 Created by: " + rs.getString("created_by"));
                System.out.println("🚦 Status: " + rs.getString("status"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- Resolve Issue ----------------
    static void resolveIssue() {
        System.out.print("Enter Issue ID to mark as resolved: ");
        int id = sc.nextInt(); sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            String update = "UPDATE issues SET status='Resolved' WHERE id=?";
            PreparedStatement ps = con.prepareStatement(update);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("✅ Issue marked as resolved!");
            else
                System.out.println("⚠ Invalid ID!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
