package frontend;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

import backend.DatabaseConnection;
public class HospitalApp extends JFrame {

   
    // Fields for Add Patient panel
    private JTextField addPatientPidField, pnameField, ageField, contactField;

    // Field for View Patient panel
    private JTextField viewPidField;

    // Fields for Add Bed panel (separate PID field here)
    private JTextField bidField, bNumberField, bTypeField, bpidField;
    // Fields for Add History panel
    private JTextField hidField, hbidField, hpidField, hdiagField, htreatField, hfromField, htoField;

    // Field for View Bed History panel
    private JTextField bedIdField;

    private JTextArea outputArea;

    public HospitalApp() {
        setTitle("Hospital Bed Management");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Add Patient", createAddPatientPanel());
        tabs.add("View Patient", createViewPatientPanel());
        tabs.add("Add Bed Info", createAddBedPanel());
        tabs.add("Add History", createAddHistoryPanel());
        tabs.add("View Bed History", createViewBedPanel());

        add(tabs, BorderLayout.CENTER);

        outputArea = new JTextArea(10, 40);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        setVisible(true);
    }

    // Connection method
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    // Panel 1: Add Patient
    private JPanel createAddPatientPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));

        addPatientPidField = new JTextField();
        pnameField = new JTextField();
        ageField = new JTextField();
        contactField = new JTextField();


        JButton addBtn = new JButton("Add Patient");
        addBtn.addActionListener(e -> addPatient());

        panel.add(new JLabel("Patient ID:"));
        panel.add(addPatientPidField);
        panel.add(new JLabel("Name:"));
        panel.add(pnameField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("Contact:"));
        panel.add(contactField);


        panel.add(new JLabel(""));
        panel.add(addBtn);

        return panel;
    }

    private void addPatient() {
        try {
            // Validate inputs
            String pidText = addPatientPidField.getText().trim();
            String pnameText = pnameField.getText().trim();
            String ageText = ageField.getText().trim();
            String contactText = contactField.getText().trim();


            if (pidText.isEmpty() || pnameText.isEmpty() || ageText.isEmpty() || contactText.isEmpty()) {
                outputArea.setText("❌ Please fill all patient fields.");
                return;
            }

            int pid = Integer.parseInt(pidText);
            int age = Integer.parseInt(ageText);

            try (Connection conn = getConnection()) {
                String sql = "INSERT INTO Person (PID, PName, Age, Contact) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, pid);
                stmt.setString(2, pnameText);
                stmt.setInt(3, age);
                stmt.setString(4, contactText);


                int rows = stmt.executeUpdate();
                outputArea.setText("✅ Patient added successfully. Rows affected: " + rows);
            }
        } catch (NumberFormatException nfe) {
            outputArea.setText("❌ Patient ID and Age must be valid integers.");
        } catch (SQLException ex) {
            outputArea.setText("❌ SQL Error: " + ex.getMessage());
        }
    }

    // Panel 2: View Patient
    private JPanel createViewPatientPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        viewPidField = new JTextField(10);
        JButton viewBtn = new JButton("View");

        JPanel top = new JPanel();

        top.add(new JLabel("Enter PID:"));
        top.add(viewPidField);
        top.add(viewBtn);

        JButton deleteBtn = new JButton("Delete");
        top.add(deleteBtn);

        deleteBtn.addActionListener(e -> deletePatient());

        ImageIcon imageIcon = new ImageIcon("C:\\Users\\muham\\Desktop\\hospital_proj\\images\\Being-Admitted-to-the-Hospital-01.jpg");
        Image image = imageIcon.getImage().getScaledInstance(600, 400, Image.SCALE_SMOOTH);
        imageIcon = new ImageIcon(image);


        JLabel imageLabel = new JLabel(imageIcon);
        panel.add(imageLabel, BorderLayout.CENTER);

        // Make the frame visible
        setVisible(true);



        panel.add(top, BorderLayout.NORTH);

        viewBtn.addActionListener(e -> viewPatient());

        return panel;
    }

    private void viewPatient() {
        try {
            String pidText = viewPidField.getText().trim();
            if (pidText.isEmpty()) {
                outputArea.setText("❌ Please enter a Patient ID.");
                return;
            }
            int pid = Integer.parseInt(pidText);

            try (Connection conn = getConnection()) {
                String sql = "SELECT * FROM Person WHERE PID = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, pid);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    outputArea.setText("🧍 Patient Details:\nPID: " + rs.getInt("PID") +
                            "\nName: " + rs.getString("PName") +
                            "\nAge: " + rs.getInt("Age") +
                            "\nContact: " + rs.getString("Contact"));
                } else {
                    outputArea.setText("⚠️ No patient found with PID " + pid);
                }
            }
        } catch (NumberFormatException nfe) {
            outputArea.setText("❌ Patient ID must be a valid integer.");
        } catch (SQLException ex) {
            outputArea.setText("❌ SQL Error: " + ex.getMessage());
        }
    }
    private void deletePatient() {
        try {
            String pidText = viewPidField.getText().trim();
            if (pidText.isEmpty()) {
                outputArea.setText("❌ Please enter a Patient ID.");
                return;
            }

            int pid = Integer.parseInt(pidText);

            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false); // begin transaction

                // Step 1: Delete from History
                PreparedStatement delHist = conn.prepareStatement("DELETE FROM History WHERE PID = ?");
                delHist.setInt(1, pid);
                delHist.executeUpdate();

                // Step 2: Delete from Bed
                PreparedStatement delBed = conn.prepareStatement("DELETE FROM Bed WHERE PID = ?");
                delBed.setInt(1, pid);
                delBed.executeUpdate();

                // Step 3: Delete from Person
                PreparedStatement delPerson = conn.prepareStatement("DELETE FROM Person WHERE PID = ?");
                delPerson.setInt(1, pid);
                int rows = delPerson.executeUpdate();

                conn.commit(); // commit all changes

                if (rows > 0) {
                    outputArea.setText("🗑️ Patient and associated records deleted successfully.");
                } else {
                    outputArea.setText("⚠️ No patient found with PID " + pid);
                }

            } catch (SQLException ex) {
                outputArea.setText("❌ SQL Error (Delete Failed): " + ex.getMessage());
            }
        } catch (NumberFormatException nfe) {
            outputArea.setText("❌ Patient ID must be a valid integer.");
        }
    }


    // Panel 3: Add Bed Info
    private JPanel createAddBedPanel() {
        JPanel panel = new JPanel(new GridLayout(9, 2, 5, 5));

        panel.add(new JLabel("Bed ID (BID):"));
        bidField = new JTextField();
        panel.add(bidField);

        panel.add(new JLabel("Bed Number (BNumber):"));
        bNumberField = new JTextField();
        panel.add(bNumberField);

        panel.add(new JLabel("Bed Type (BType):"));
        bTypeField = new JTextField();
        panel.add(bTypeField);

        panel.add(new JLabel("patientid ID (pid):"));
        bpidField= new JTextField();
        panel.add(bpidField);





        panel.add(new JLabel(""));

        JButton addButton = new JButton("Add Bed");
        addButton.addActionListener(e -> addBed());
        panel.add(addButton);

        return panel;
    }

    private void addBed() {
        try {

            String bidText = bidField.getText().trim();
            String bNumberText = bNumberField.getText().trim();
            String bTypeText = bTypeField.getText().trim();
            String pidText = bpidField.getText().trim();



            if (bidText.isEmpty() || bNumberText.isEmpty() || bTypeText.isEmpty() || pidText.isEmpty()) {
                outputArea.setText("❌ Please fill all bed fields   ");
                return;
            }

            int bid = Integer.parseInt(bidText);
            try (Connection conn = getConnection()) {

                String sql = "INSERT INTO Bed (BID, BNumber, BType, PID) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, bid);
                stmt.setString(2, bNumberText);
                stmt.setString(3, bTypeText);
                stmt.setString(4, pidText);


                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    outputArea.setText("✅ Bed added successfully.");
                } else {
                    outputArea.setText("⚠️ Bed was not added.");
                }




        } catch (SQLException ex) {
            outputArea.setText("❌ SQL Error: " + ex.getMessage());
        }

    } catch (NumberFormatException nfe) {
        outputArea.setText("❌ BID and PID must be valid integers.");
    }
}



    // Panel 4: View Bed History
    private JPanel createAddHistoryPanel() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));

        hidField = new JTextField();
        hbidField = new JTextField();
        hpidField = new JTextField();
        hdiagField = new JTextField();
        htreatField = new JTextField();
        hfromField = new JTextField();
        htoField = new JTextField();

        JButton addHistoryBtn = new JButton("Add History");
        addHistoryBtn.addActionListener(e -> addHistory());

        panel.add(new JLabel("History ID (HID):"));
        panel.add(hidField);
        panel.add(new JLabel("Bed ID (BID):"));
        panel.add(hbidField);
        panel.add(new JLabel("Patient ID (PID):"));
        panel.add(hpidField);
        panel.add(new JLabel("Diagnosis:"));
        panel.add(hdiagField);
        panel.add(new JLabel("Treatment:"));
        panel.add(htreatField);
        panel.add(new JLabel("From Date (YYYY-MM-DD):"));
        panel.add(hfromField);
        panel.add(new JLabel("To Date (YYYY-MM-DD):"));
        panel.add(htoField);
        panel.add(new JLabel(""));
        panel.add(addHistoryBtn);

        return panel;
    }
    private void addHistory() {
        try {
            String hidText = hidField.getText().trim();
            String bidText = hbidField.getText().trim();
            String pidText = hpidField.getText().trim();
            String diagnosis = hdiagField.getText().trim();
            String treatment = htreatField.getText().trim();
            String fromDate = hfromField.getText().trim();
            String toDate = htoField.getText().trim();

            if (hidText.isEmpty() || bidText.isEmpty() || pidText.isEmpty() ||
                    diagnosis.isEmpty() || treatment.isEmpty() || fromDate.isEmpty() || toDate.isEmpty()) {
                outputArea.setText("❌ Please fill all history fields.");
                return;
            }

            int hid = Integer.parseInt(hidText);
            int bid = Integer.parseInt(bidText);
            int pid = Integer.parseInt(pidText);
            try (Connection conn = getConnection()) {
            String fetchBedDetails = "SELECT BNumber, BType FROM Bed WHERE BID = ?";
            PreparedStatement stmt = conn.prepareStatement(fetchBedDetails);
            stmt.setInt(1, bid);
            ResultSet rs = stmt.executeQuery();

            String bNumber = "", bType = "";
            if (rs.next()) {
                bNumber = rs.getString("BNumber");
                bType = rs.getString("BType");
            }


                String checkSql = """
                           SELECT h.* FROM bed b JOIN history h ON b.BID = h.BID 
                         WHERE b.BNumber = ? AND b.BType = ?
                          AND (
                           (? BETWEEN h.FromDate AND h.ToDate)
                          OR (? BETWEEN h.FromDate AND h.ToDate)
                            OR (h.FromDate BETWEEN ? AND ?)
                                   )
                              """;

                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setString(1, bNumber);  // from JTextField
                checkStmt.setString(2, bType);    // from JTextField
                checkStmt.setString(3, fromDate);
                checkStmt.setString(4, toDate);
                checkStmt.setString(5, fromDate);
                checkStmt.setString(6, toDate);

                ResultSet rs1 = checkStmt.executeQuery();
                if (rs1.next()) {
                    outputArea.setText("❌ Bed already assigned in this range. Please choose different dates.");
                    return;
                }

                //  no conflict
                String sql = "INSERT INTO History (HID, BID, PID, Diagnosis, Treatment, FromDate, ToDate) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt1 = conn.prepareStatement(sql);
                stmt1.setInt(1, hid);
                stmt1.setInt(2, bid);
                stmt1.setInt(3, pid);
                stmt1.setString(4, diagnosis);
                stmt1.setString(5, treatment);
                stmt1.setString(6, fromDate);
                stmt1.setString(7, toDate);

                int rows = stmt1.executeUpdate();
                if (rows > 0) {
                    outputArea.setText("✅ History added successfully.");
                } else {
                    outputArea.setText("⚠️ Failed to add history.");
                }
            }

        } catch (NumberFormatException nfe) {
            outputArea.setText("❌ HID, BID, and PID must be valid integers.");
        } catch (SQLException ex) {
            outputArea.setText("❌ SQL Error: " + ex.getMessage());
        }
    }


    //panel5
    private JPanel createViewBedPanel() {
        // Load and scale image
        ImageIcon imageIcon = new ImageIcon("C:\\Users\\muham\\Desktop\\hospital_proj\\images\\bed.jpg");
        Image image = imageIcon.getImage().getScaledInstance(600, 400, Image.SCALE_SMOOTH);
        imageIcon = new ImageIcon(image);

        // Create label with background image
        JLabel backgroundLabel = new JLabel(imageIcon);
        backgroundLabel.setLayout(new BorderLayout());  // allow adding components

        // Top panel with controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER));

        bedIdField = new JTextField(10);
        JButton viewBtn = new JButton("View History");

        top.add(new JLabel("Enter Bed ID:"));
        top.add(bedIdField);
        top.add(viewBtn);

        backgroundLabel.add(top, BorderLayout.NORTH);

        viewBtn.addActionListener(e -> viewBedHistory());

        // Wrap it all in a JPanel to return
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(backgroundLabel, BorderLayout.CENTER);

        return panel;
    }



    private void viewBedHistory() {
        try {
            String bedIdText = bedIdField.getText().trim();
            if (bedIdText.isEmpty()) {
                outputArea.setText("❌ Please enter a Bed ID.");
                return;
            }
            int bid = Integer.parseInt(bedIdText);

            try (Connection conn = getConnection()) {
                // First, get BNumber and BType using BID
                String bedDetailsSql = "SELECT BNumber, BType FROM Bed WHERE BID = ?";
                PreparedStatement bedStmt = conn.prepareStatement(bedDetailsSql);
                bedStmt.setInt(1, bid);
                ResultSet bedRs = bedStmt.executeQuery();

                String bNumber = null, bType = null;
                if (bedRs.next()) {
                    bNumber = bedRs.getString("BNumber");
                    bType = bedRs.getString("BType");
                } else {
                    outputArea.setText("⚠️ No bed found with BID " + bid);
                    return;
                }

                // Now get history using BNumber and BType (join with Bed table)
                String historySql = """
                SELECT h.* FROM History h 
                JOIN Bed b ON h.BID = b.BID
                WHERE b.BNumber = ? AND b.BType = ?
            """;
                PreparedStatement histStmt = conn.prepareStatement(historySql);
                histStmt.setString(1, bNumber);
                histStmt.setString(2, bType);
                ResultSet histRs = histStmt.executeQuery();

                StringBuilder result = new StringBuilder("🛏️ Bed History for BNumber: " + bNumber + ", BType: " + bType + "\n\n");
                if (!histRs.isBeforeFirst()) {
                    outputArea.setText("⚠️ No history found for Bed Number: " + bNumber + " and Type: " + bType);
                    return;
                }

                while (histRs.next()) {
                    result.append("HID: ").append(histRs.getInt("HID"))
                            .append(", PID: ").append(histRs.getInt("PID"))
                            .append(", Diagnosis: ").append(histRs.getString("Diagnosis"))
                            .append(", Treatment: ").append(histRs.getString("Treatment"))
                            .append(", From: ").append(histRs.getString("FromDate"))
                            .append(", To: ").append(histRs.getString("ToDate")).append("\n");
                }

                outputArea.setText(result.toString());
            }

        } catch (NumberFormatException nfe) {
            outputArea.setText("❌ Bed ID must be a valid integer.");
        } catch (SQLException ex) {
            outputArea.setText("❌ SQL Error: " + ex.getMessage());
        }
    }


    public static void main(String[] args) {
        new HospitalApp();
    }
}
