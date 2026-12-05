
package com.hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hospital_tracker";
    private static final String USER = "root";

    // IMPORTANT: Replace this with your MySQL root password
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    private static JFrame frame;
    private static JTable bedTable;
    private static JTable patientTable;
    private static JTable admissionTable;
    private static JLabel dashboardLabel;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showLogin);
    }

    private static void showLogin() {
        UIManager.put("OptionPane.background", new java.awt.Color(245, 248, 252));
UIManager.put("Panel.background", new java.awt.Color(245, 248, 252));
UIManager.put("OptionPane.messageFont",
        new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
UIManager.put("TextField.font",
        new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
UIManager.put("PasswordField.font",
        new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
UIManager.put("Button.font",
        new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        Object[] fields = {
                "Username:", username,
                "Password:", password
        };

        int result = JOptionPane.showConfirmDialog(
                null, fields, "Hospital Admin Login",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            if (username.getText().equals("admin")
                    && new String(password.getPassword()).equals("admin123")) {
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(null,
                        "Invalid username or password!");
                showLogin();
            }
        }
    }

    private static void showDashboard() {

        // Modern hospital theme
        UIManager.put("Panel.background", new Color(245, 248, 252));
        UIManager.put("TabbedPane.background", new Color(245, 248, 252));
        UIManager.put("TabbedPane.foreground", new Color(25, 45, 75));
        UIManager.put("TabbedPane.selected", Color.WHITE);

        UIManager.put("Button.background", new Color(20, 130, 150));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));

        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 15));
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", new Color(35, 50, 70));
        UIManager.put("Table.selectionBackground", new Color(190, 230, 235));
        UIManager.put("Table.selectionForeground", Color.BLACK);

        UIManager.put("TableHeader.background", new Color(25, 50, 85));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 14));

        UIManager.put("OptionPane.messageFont",
                new Font("Segoe UI", Font.PLAIN, 14));

        frame = new JFrame("Hospital Bed Availability & Admission Tracker");
        frame.setSize(1000, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        JPanel dashboardPanel = new JPanel(new BorderLayout());
        dashboardLabel = new JLabel("", SwingConstants.CENTER);
        dashboardLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JButton refreshDashboard = new JButton("Refresh Dashboard");
        refreshDashboard.addActionListener(e -> refreshAll());

        dashboardPanel.add(dashboardLabel, BorderLayout.CENTER);
        dashboardPanel.add(refreshDashboard, BorderLayout.SOUTH);

        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Bed Management", createBedPanel());
        tabs.addTab("Patient Registration", createPatientPanel());
        tabs.addTab("Admissions & Discharge", createAdmissionPanel());

        frame.add(tabs);
        frame.setVisible(true);

        refreshAll();
    }

    private static JPanel createBedPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        bedTable = new JTable();
        panel.add(new JScrollPane(bedTable), BorderLayout.CENTER);

        JButton addBed = new JButton("Add Bed");
        JButton refresh = new JButton("Refresh");

        addBed.addActionListener(e -> addBed());
        refresh.addActionListener(e -> refreshAll());

        JPanel buttons = new JPanel();
        buttons.add(addBed);
        buttons.add(refresh);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    
private static JPanel createPatientPanel() {
    JPanel panel = new JPanel(new BorderLayout());

    patientTable = new JTable();
    panel.add(new JScrollPane(patientTable), BorderLayout.CENTER);

    // Search section
    JPanel searchPanel = new JPanel();
    JTextField searchField = new JTextField(18);
    JButton searchButton = new JButton("Search Patient");

    searchPanel.add(new JLabel("Search by ID or Name:"));
    searchPanel.add(searchField);
    searchPanel.add(searchButton);

    searchButton.addActionListener(e ->
        searchPatients(searchField.getText().trim())
    );

    panel.add(searchPanel, BorderLayout.NORTH);

    // Existing buttons
    JButton register = new JButton("Register Patient");
    JButton refresh = new JButton("Refresh");

    register.addActionListener(e -> registerPatient());
    refresh.addActionListener(e -> refreshAll());

    JPanel buttons = new JPanel();
    buttons.add(register);
    buttons.add(refresh);

    panel.add(buttons, BorderLayout.SOUTH);

    return panel;
}

    private static JPanel createAdmissionPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        admissionTable = new JTable();
        panel.add(new JScrollPane(admissionTable), BorderLayout.CENTER);

        JButton admit = new JButton("Admit Patient");
        JButton discharge = new JButton("Discharge Selected");
        JButton refresh = new JButton("Refresh");

        admit.addActionListener(e -> admitPatient());
        discharge.addActionListener(e -> dischargePatient());
        refresh.addActionListener(e -> refreshAll());

        JPanel buttons = new JPanel();
        buttons.add(admit);
        buttons.add(discharge);
        buttons.add(refresh);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private static void addBed() {
        JTextField ward = new JTextField();
        JTextField type = new JTextField();

        Object[] fields = {
                "Ward Name:", ward,
                "Bed Type:", type
        };

        int result = JOptionPane.showConfirmDialog(
                frame, fields, "Add New Bed",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO beds (ward_name, bed_type) VALUES (?, ?)")) {

                ps.setString(1, ward.getText());
                ps.setString(2, type.getText());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Bed added successfully!");
                refreshAll();

            } catch (SQLException ex) {
                showError(ex);
            }
        }
    }

    private static void registerPatient() {
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField gender = new JTextField();
        JTextField phone = new JTextField();

        Object[] fields = {
                "Patient Name:", name,
                "Age:", age,
                "Gender:", gender,
                "Phone:", phone
        };

        int result = JOptionPane.showConfirmDialog(
                frame, fields, "Register Patient",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try (Connection con = getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO patients (name, age, gender, phone) "
                                 + "VALUES (?, ?, ?, ?)")) {

                ps.setString(1, name.getText());
                ps.setInt(2, Integer.parseInt(age.getText()));
                ps.setString(3, gender.getText());
                ps.setString(4, phone.getText());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame,
                        "Patient registered successfully!");
                refreshAll();

            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private static void admitPatient() {
        String patientIdText = JOptionPane.showInputDialog(
                frame, "Enter Patient ID:");
        if (patientIdText == null) return;

        String bedIdText = JOptionPane.showInputDialog(
                frame, "Enter Available Bed ID:");
        if (bedIdText == null) return;

        int patientId;
        int bedId;

        try {
            patientId = Integer.parseInt(patientIdText);
            bedId = Integer.parseInt(bedIdText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter valid numeric IDs.");
            return;
        }

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try {
                // Check that the patient exists
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT patient_id FROM patients WHERE patient_id = ?")) {
                    ps.setInt(1, patientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Patient ID does not exist.");
                        }
                    }
                }

                // Lock and check the bed
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT status FROM beds WHERE bed_id = ? FOR UPDATE")) {
                    ps.setInt(1, bedId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Bed ID does not exist.");
                        }
                        if (!rs.getString("status").equalsIgnoreCase("Available")) {
                            throw new SQLException("Bed is not available.");
                        }
                    }
                }

                // Create admission
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO admissions "
                                + "(patient_id, bed_id, admission_date, status) "
                                + "VALUES (?, ?, CURDATE(), 'Admitted')")) {
                    ps.setInt(1, patientId);
                    ps.setInt(2, bedId);
                    ps.executeUpdate();
                }

                // Mark bed occupied
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE beds SET status = 'Occupied' WHERE bed_id = ?")) {
                    ps.setInt(1, bedId);
                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(frame,
                        "Patient admitted successfully!");
                refreshAll();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private static void dischargePatient() {
        int selectedRow = admissionTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame,
                    "Please select an admission record.");
            return;
        }

        int admissionId = Integer.parseInt(
                admissionTable.getValueAt(selectedRow, 0).toString());

        String status = admissionTable.getValueAt(selectedRow, 5).toString();

        if (!status.equalsIgnoreCase("Admitted")) {
            JOptionPane.showMessageDialog(frame,
                    "This patient has already been discharged.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame, "Discharge this patient?",
                "Confirm Discharge", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try {
                int bedId;

                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT bed_id FROM admissions "
                                + "WHERE admission_id = ? AND status = 'Admitted' "
                                + "FOR UPDATE")) {
                    ps.setInt(1, admissionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Admission record not found or already discharged.");
                        }
                        bedId = rs.getInt("bed_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE admissions SET status = 'Discharged', "
                                + "discharge_date = CURDATE() "
                                + "WHERE admission_id = ?")) {
                    ps.setInt(1, admissionId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE beds SET status = 'Available' WHERE bed_id = ?")) {
                    ps.setInt(1, bedId);
                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(frame,
                        "Patient discharged. Bed is now available.");
                refreshAll();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private static void refreshAll() {
        refreshBeds();
        refreshPatients();
        refreshAdmissions();
        refreshDashboard();
    }

    private static void refreshBeds() {
        bedTable.setModel(loadTable(
                "SELECT bed_id, ward_name, bed_type, status FROM beds"));
    }

    private static void refreshPatients() {
        patientTable.setModel(loadTable(
                "SELECT patient_id, name, age, gender, phone FROM patients"));
    }

private static void searchPatients(String search) {

    if (search.isEmpty()) {
        refreshPatients();
        return;
    }

    String query = "SELECT patient_id, name, age, gender, phone " +
                   "FROM patients " +
                   "WHERE CAST(patient_id AS CHAR) LIKE ? " +
                   "OR name LIKE ?";

    try (Connection con = getConnection();
         PreparedStatement ps = con.prepareStatement(query)) {

        ps.setString(1, "%" + search + "%");
        ps.setString(2, "%" + search + "%");

        ResultSet rs = ps.executeQuery();

        DefaultTableModel model = new DefaultTableModel();

        model.addColumn("Patient ID");
        model.addColumn("Name");
        model.addColumn("Age");
        model.addColumn("Gender");
        model.addColumn("Phone");

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("patient_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("phone")
            });
        }

        patientTable.setModel(model);

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "No patient found!");
        }

    } catch (SQLException ex) {
        showError(ex);
    }
}

    private static void refreshAdmissions() {
        admissionTable.setModel(loadTable(
                "SELECT a.admission_id, p.name AS patient_name, "
                        + "b.ward_name, b.bed_type, a.admission_date, "
                        + "a.status, a.discharge_date, a.bed_id "
                        + "FROM admissions a "
                        + "JOIN patients p ON a.patient_id = p.patient_id "
                        + "JOIN beds b ON a.bed_id = b.bed_id "
                        + "ORDER BY a.admission_id DESC"));
    }

    private static DefaultTableModel loadTable(String query) {
        DefaultTableModel model = new DefaultTableModel();

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(meta.getColumnLabel(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columnCount];

                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }

                model.addRow(row);
            }

        } catch (SQLException ex) {
            showError(ex);
        }

        return model;
    }

    private static void refreshDashboard() {
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {

            int totalBeds = getCount(st, "SELECT COUNT(*) FROM beds");
            int availableBeds = getCount(st,
                    "SELECT COUNT(*) FROM beds WHERE status = 'Available'");
            int occupiedBeds = getCount(st,
                    "SELECT COUNT(*) FROM beds WHERE status = 'Occupied'");
            int admittedPatients = getCount(st,
                    "SELECT COUNT(*) FROM admissions WHERE status = 'Admitted'");

            dashboardLabel.setText(
    "<html><center>"
    + "<h1 style='color:#19365B;'>HOSPITAL DASHBOARD</h1>"
    + "<p style='color:#64748B;'>Bed Availability & Admission Overview</p>"
    + "<br>"
    + "<table cellpadding='15' cellspacing='8'>"
    + "<tr>"
    + "<td bgcolor='#9ac1f3' width='180'>"
    + "<font color='white'><h2>" + totalBeds + "</h2>"
    + "<b>Total Beds</b></font></td>"
    + "<td bgcolor='#159A8C' width='180'>"
    + "<font color='white'><h2>" + availableBeds + "</h2>"
    + "<b>Available Beds</b></font></td>"
    + "</tr>"
    + "<tr>"
    + "<td bgcolor='#E59B27' width='180'>"
    + "<font color='white'><h2>" + occupiedBeds + "</h2>"
    + "<b>Occupied Beds</b></font></td>"
    + "<td bgcolor='#4B70C8' width='180'>"
    + "<font color='white'><h2>" + admittedPatients + "</h2>"
    + "<b>Admitted Patients</b></font></td>"
    + "</tr>"
    + "</table>"
    + "</center></html>"
);

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private static int getCount(Statement st, String query)
            throws SQLException {
        try (ResultSet rs = st.executeQuery(query)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void showError(Exception ex) {
        JOptionPane.showMessageDialog(
                frame,
                "Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
