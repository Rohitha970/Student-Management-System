package ui;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import database.DBConnection;

public class Dashboard extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private Color sidebarColor = new Color(44, 62, 80);
    private Color activeColor = new Color(52, 152, 219);
    private Color deleteColor = new Color(231, 76, 60);

    public Dashboard() {
        setTitle("Student Management System | Admin Portal");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        String[] actions = {"Add Student", "Assign Course", "Enter Attendance", "Enter Marks", "Generate Report", "Delete Student", "Logout"};
        for (String act : actions) {
            JButton btn = createMenuButton(act);
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        add(sidebar, BorderLayout.WEST);

        // --- TABLE ---
        String[] cols = {"Reg ID", "Name", "Course", "Attendance %", "Marks"};
        tableModel = new DefaultTableModel(cols, 0);
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        
        loadData();
        add(new JScrollPane(studentTable), BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBackground(text.equals("Delete Student") ? deleteColor : activeColor);
        btn.setForeground(Color.WHITE);
        btn.addActionListener(e -> handleAction(text));
        return btn;
    }

    private void handleAction(String action) {
        switch (action) {
            case "Add Student": addStudent(); break;
            case "Assign Course": updateField("course", "Enter Course Name:"); break;
            case "Enter Attendance": updateField("attendance", "Enter Attendance Percentage:"); break;
            case "Enter Marks": updateField("marks", "Enter Student Marks:"); break;
            case "Generate Report": generateSpecificReport(); break;
            case "Delete Student": deleteStudent(); break;
            case "Logout": System.exit(0); break;
        }
    }

    private void addStudent() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        Object[] fields = {"ID:", id, "Name:", name};
        if (JOptionPane.showConfirmDialog(this, fields, "Register Student", 2) == 0) {
            executeSQL("INSERT INTO students VALUES (?, ?, 'Not Assigned', 0, 0)", id.getText(), name.getText());
        }
    }

    private void updateField(String column, String msg) {
        String id = JOptionPane.showInputDialog("Enter Reg ID:");
        String val = JOptionPane.showInputDialog(msg);
        if (id != null && val != null) {
            executeSQL("UPDATE students SET " + column + " = ? WHERE reg_id = ?", val, id);
        }
    }

    private void deleteStudent() {
        String id = JOptionPane.showInputDialog("Enter ID to DELETE:");
        if (id != null && JOptionPane.showConfirmDialog(this, "Confirm delete " + id + "?", "Warning", 0) == 0) {
            executeSQL("DELETE FROM students WHERE reg_id = ?", id, null);
        }
    }

    private void generateSpecificReport() {
        String id = JOptionPane.showInputDialog("Enter Reg ID for Report Card:");
        if (id == null) return;

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM students WHERE reg_id = ?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String htmlReport = String.format(
                    "<html><body style='width: 250px; padding: 10px;'>" +
                    "<h2 style='text-align:center; color:#2c3e50;'>STUDENT REPORT CARD</h2>" +
                    "<hr><br>" +
                    "<b>ID:</b> %s<br><br>" +
                    "<b>Name:</b> %s<br><br>" +
                    "<b>Course:</b> %s<br><br>" +
                    "<b>Attendance:</b> %d%%<br><br>" +
                    "<b>Marks:</b> %d/100<br><br>" +
                    "<h3 style='text-align:center; color:%s;'>RESULT: %s</h3>" +
                    "</body></html>",
                    rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5),
                    (rs.getInt(5) >= 40 ? "green" : "red"), (rs.getInt(5) >= 40 ? "PASSED" : "FAILED")
                );
                JOptionPane.showMessageDialog(this, new JLabel(htmlReport), "Official Report", JOptionPane.PLAIN_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "ID not found!");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void executeSQL(String sql, String v1, String v2) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, v1);
            if (v2 != null) ps.setString(2, v2);
            ps.executeUpdate();
            refresh();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    private void refresh() {
        tableModel.setRowCount(0);
        loadData();
    }

    private void loadData() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}