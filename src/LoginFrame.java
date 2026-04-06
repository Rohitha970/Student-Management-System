import javax.swing.*;
import java.awt.*;
import database.DBConnection;
import ui.Dashboard;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;

    public LoginFrame() {
        setTitle("Student Management System | Login");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(236, 240, 241));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Username:"), gbc);
        userField = new JTextField(15);
        gbc.gridx = 1; add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Password:"), gbc);
        passField = new JPasswordField(15);
        gbc.gridx = 1; add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(52, 152, 219));
        loginBtn.setForeground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 2; add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, userField.getText());
                ps.setString(2, new String(passField.getPassword()));
                if (ps.executeQuery().next()) {
                    new Dashboard().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials!");
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    public static void main(String[] args) {
        new LoginFrame().setVisible(true);
    }
}