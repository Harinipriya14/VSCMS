import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ServiceForm extends JFrame {

    JComboBox<String> vehicleBox, mechanicBox;
    JTextField txtDate, txtDescription;
    JButton saveBtn;

    public ServiceForm() {
        setTitle("Add Service");
        setSize(470, 400);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel vehicleIdLabel = new JLabel("Vehicle ID:");
        vehicleIdLabel.setBounds(50, 90, 150, 25);
        add(vehicleIdLabel);

        vehicleBox = new JComboBox<>();
        vehicleBox.setBounds(220, 90, 180, 25);
        add(vehicleBox);

        JLabel mechanicIdLabel = new JLabel("Mechanic ID:");
        mechanicIdLabel.setBounds(50, 130, 150, 25);
        add(mechanicIdLabel);

        mechanicBox = new JComboBox<>();
        mechanicBox.setBounds(220, 130, 180, 25);
        add(mechanicBox);

        JLabel dateLabel = new JLabel("Service Date (YYYY-MM-DD):");
        dateLabel.setBounds(50, 170, 165, 25);
        add(dateLabel);

        txtDate = new JTextField();
        txtDate.setBounds(220, 170, 180, 25);
        add(txtDate);

        JLabel descLabel = new JLabel("Service Type:");
        descLabel.setBounds(50, 210, 150, 25);
        add(descLabel);

        txtDescription = new JTextField();
        txtDescription.setBounds(220, 210, 180, 25);
        add(txtDescription);

        saveBtn = new JButton("Save");
        saveBtn.setBounds(185, 260, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        loadVehicles();
        loadMechanics();

        saveBtn.addActionListener(e -> saveService());

        setVisible(true);
    }

    private void loadVehicles() {
        String sql = "SELECT vehicle_id FROM Vehicle ORDER BY vehicle_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                vehicleBox.addItem(rs.getString("vehicle_id"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading vehicles: " + e.getMessage());
        }
    }

    private void loadMechanics() {
        String sql = "SELECT mechanic_id FROM Mechanic ORDER BY mechanic_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mechanicBox.addItem(rs.getString("mechanic_id"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading mechanics: " + e.getMessage());
        }
    }

    private void saveService() {
        String vehicleId = (String) vehicleBox.getSelectedItem();
        String mechanicId = (String) mechanicBox.getSelectedItem();
        String dateText = txtDate.getText().trim();
        String serviceType = txtDescription.getText().trim();

        if (vehicleId == null || mechanicId == null || dateText.isEmpty() || serviceType.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields and select Vehicle ID and Mechanic ID.");
            return;
        }

        Date serviceDate;
        try {
            serviceDate = Date.valueOf(dateText);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        String sql = "INSERT INTO Service(vehicle_id, mechanic_id, service_date, service_type) VALUES(?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, Integer.parseInt(vehicleId));
            pst.setInt(2, Integer.parseInt(mechanicId));
            pst.setDate(3, serviceDate);
            pst.setString(4, serviceType);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Service added successfully!");
            txtDate.setText("");
            txtDescription.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
