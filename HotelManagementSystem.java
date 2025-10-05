import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;

public class HotelManagementSystem {

    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USER = "root"; // your MySQL username
    private static final String PASSWORD = "system"; // your MySQL password

    public static Scanner sc = new Scanner(System.in);

    // ===== Utility: Password Hashing =====
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    // ===== ADMIN LOGIN =====
    public static boolean adminLogin() {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String query = "SELECT * FROM admin WHERE email=? AND password=?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, hashPassword(password));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("✅ Login Successful! Welcome Admin.");
                return true;
            } else {
                System.out.println("❌ Invalid Email or Password.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== STAFF LOGIN =====
    public static boolean staffLogin() {
        System.out.println("\n--- Staff Login ---");
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String query = "SELECT * FROM staff WHERE email=? AND password=?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, hashPassword(password));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("✅ Login Successful! Welcome Staff.");
                return true;
            } else {
                System.out.println("❌ Invalid Email or Password.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== ADMIN MENU =====
    public static void adminMenu() {
        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. View All Bookings");
            System.out.println("2. Download Customer Bill");
            System.out.println("3. Delete Booking");
            System.out.println("4. Update Staff");
            System.out.println("5. View Staff Details");
            System.out.println("6. Add Staff:");
            System.out.println("7. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:  viewBookings(); break;
                case 2:   {
                    System.out.print("Enter Booking ID to download bill: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                        generateBill(id, conn);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } break;
                case 3:  deleteBooking(); break;
                case 4:  updateStaff(); break;
                case 5:  viewStaffs(); break;
                case 6:  addStaff(); break;
                case 7:  {
                    System.out.println("👋 Admin Logged Out. Exiting Program...");
                    System.exit(0);
                }
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ===== STAFF MENU =====
    public static void staffMenu() {
        while (true) {
            System.out.println("\n=== Staff Menu ===");
            System.out.println("1. View All Bookings");
            System.out.println("2. Download Customer Bill");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:  viewBookings(); break;
                case 2:   {
                    System.out.print("Enter Booking ID to download bill: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                        generateBill(id, conn);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } break;
                case 3: {
                    System.out.println("👋 Staff Logged Out. Exiting Program...");
                    System.exit(0);
                }
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ===== CUSTOMER MENU =====
    public static void customerMenu() {
        while (true) {
            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. Add Booking");
            System.out.println("2. Download Bill");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:  addBooking(); break;
                case 2:  {
                    System.out.print("Enter Booking ID to download bill: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                        generateBill(id, conn);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } break;
                case 3: {
                    System.out.println("👋 Customer Logged Out. Exiting Program...");
                    System.exit(0);
                }
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    // ===== View Bookings =====
    public static void viewBookings() {
        String sql = "SELECT * FROM bookings";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- All Bookings ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        ", Name: " + rs.getString("customer_name") +
                        ", Room: " + rs.getString("room_type") +
                        ", Check-in: " + rs.getDate("check_in") +
                        ", Check-out: " + rs.getDate("check_out"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Delete Booking =====
    public static void deleteBooking() {
        System.out.print("Enter Booking ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM bookings WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("✅ Booking deleted!");
            else System.out.println("❌ Booking not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Add Booking =====
    public static void addBooking() {
        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Room Type (Deluxe/Standard): ");
        String room = sc.nextLine();
        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();
        System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
        String checkIn = sc.nextLine();
        System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
        String checkOut = sc.nextLine();

        String sql = "INSERT INTO bookings(customer_name, room_type, phone, check_in, check_out) VALUES(?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, room);
            ps.setString(3, phone);
            ps.setDate(4, Date.valueOf(checkIn));
            ps.setDate(5, Date.valueOf(checkOut));
            ps.executeUpdate();
            System.out.println("✅ Booking Added Successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Generate Bill PDF =====
    public static void generateBill(int id, Connection conn) {
        try {
            String sql = "SELECT * FROM bookings WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String fileName = "Bill_" + id + ".pdf";
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(fileName));
                document.open();

                Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
                Paragraph title = new Paragraph("Hotel Stay Bill", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                document.add(new Paragraph("------------------------------------------------------------"));
                document.add(new Paragraph("\n"));

                document.add(new Paragraph("Booking ID: " + rs.getInt("id")));
                document.add(new Paragraph("Customer Name: " + rs.getString("customer_name")));
                document.add(new Paragraph("Room Type: " + rs.getString("room_type")));
                document.add(new Paragraph("Check-in: " + rs.getDate("check_in")));
                document.add(new Paragraph("Check-out: " + rs.getDate("check_out")));
                document.add(new Paragraph("Phone: " + rs.getString("phone")));
                document.add(new Paragraph("\n"));

                int pricePerDay = rs.getString("room_type").equalsIgnoreCase("Deluxe") ? 1000 : 700;
                long days = (rs.getDate("check_out").getTime() - rs.getDate("check_in").getTime()) / (1000 * 60 * 60 * 24);
                int totalAmount = (int) (days * pricePerDay);

                document.add(new Paragraph("Room Price per Day: ₹" + pricePerDay));
                document.add(new Paragraph("Total Days: " + days));
                document.add(new Paragraph("------------------------------------------------------------"));
                document.add(new Paragraph("Total Amount: ₹" + totalAmount));
                document.add(new Paragraph("\nThank you for staying with us!"));

                document.close();
                System.out.println("✅ Bill generated: " + fileName);
            } else {
                System.out.println("❌ Booking ID not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====VIEW STAFF====
    public static void viewStaffs() {
        String sql = "SELECT * FROM staff";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nID | Name | Email | Password | Role | Phone | Salary");
            System.out.println("-----------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %s | %-10s | %.2f%n |",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getDouble("salary"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // ====ADD STAFF====
    public static void addStaff() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter Staff Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();
            System.out.print("Enter Role: ");
            String role = sc.nextLine();
            System.out.print("Enter Phone: ");
            String phone = sc.nextLine();
            System.out.print("Enter Salary: ");
            double salary = Double.parseDouble(sc.nextLine());

            String sql = "INSERT INTO staff(name,email,password,role,phone,salary) VALUES(?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashPassword(password));
            ps.setString(4, role);
            ps.setString(5, phone);
            ps.setDouble(6, salary);

            ps.executeUpdate();
            System.out.println("✅ Staff added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ====UPDATE STAFF====
    public static void updateStaff() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter Staff ID to Update: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("New Name: ");
            String name = sc.nextLine();
            System.out.print("New Email: ");
            String email = sc.nextLine();
            System.out.println("Enter password:");
            String password = sc.nextLine();
            System.out.print("New Role: ");
            String role = sc.nextLine();
            System.out.print("New Phone: ");
            String phone = sc.nextLine();
            System.out.print("New Salary: ");
            double salary = Double.parseDouble(sc.nextLine());

            String sql = "UPDATE staff SET name=?, email=?, password=?, role=?, phone=?, salary=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setString(5, phone);
            ps.setDouble(6, salary);
            ps.setInt(6, id);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "✅ Staff updated successfully!" : "⚠ Staff ID not found.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    

    // ===== MAIN MENU =====
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== AR Hotel Management System ===");
            System.out.println("1. Admin");
            System.out.println("2. Staff");
            System.out.println("3. Customer");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:  { if (adminLogin()) adminMenu(); break; }
                case 2:  { if (staffLogin()) staffMenu(); break; }
                case 3:  customerMenu(); break;
                case 4:  {
                    System.out.println("👋 Thank you for using Hotel Management System!");
                    return;
                }
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }
}
