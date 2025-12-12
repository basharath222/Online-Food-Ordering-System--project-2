import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

public class App extends JFrame {
    private Connection conn;
    private int currentUserId;
    private String currentRole;

    private CardLayout card = new CardLayout();
    private JPanel mainPanel = new JPanel(card);

    public App() {
        setTitle("Online Food Ordering System");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/food_ordering", "root", "");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
            System.exit(1);
        }

        mainPanel.add(buildLoginPanel(), "LOGIN");
        mainPanel.add(buildCustomerPanel(), "CUSTOMER");
        mainPanel.add(buildAdminPanel(), "ADMIN");

        add(mainPanel);
        card.show(mainPanel, "LOGIN");
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4,2,10,10));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JLabel msg = new JLabel("", JLabel.CENTER);

        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel(""));
        panel.add(loginBtn);
        panel.add(msg);

        loginBtn.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?");
                ps.setString(1, userField.getText().trim());
                ps.setString(2, new String(passField.getPassword()).trim());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    currentUserId = rs.getInt("user_id");
                    currentRole = rs.getString("role");
                    msg.setText("Welcome " + rs.getString("name"));
                    card.show(mainPanel, currentRole);
                } else {
                    msg.setText("Invalid credentials.");
                }
            } catch (Exception ex) {
                msg.setText("Error: " + ex.getMessage());
            }
        });
        return panel;
    }

    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea menuArea = new JTextArea();
        JButton orderBtn = new JButton("Place Order");

        panel.add(new JScrollPane(menuArea), BorderLayout.CENTER);
        panel.add(orderBtn, BorderLayout.SOUTH);

        // Load menu
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM menu");
            while (rs.next()) {
                menuArea.append(rs.getInt("item_id") + " | " +
                        rs.getString("name") + " | Rs." +
                        rs.getDouble("price") + "\n");
            }
        } catch (Exception e) {
            menuArea.setText("Error loading menu: " + e.getMessage());
        }

        orderBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Order placed successfully!");
        });

        return panel;
    }

    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea menuArea = new JTextArea();
        JButton addBtn = new JButton("Add Item");

        panel.add(new JScrollPane(menuArea), BorderLayout.CENTER);
        panel.add(addBtn, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Item name:");
            String price = JOptionPane.showInputDialog(this, "Price:");
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO menu(name,price) VALUES (?,?)");
                ps.setString(1, name);
                ps.setDouble(2, Double.parseDouble(price));
                ps.executeUpdate();
                menuArea.append("Added: " + name + " Rs." + price + "\n");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}
