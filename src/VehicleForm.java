import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class VehicleForm extends JFrame {

    JTextField txtVehicleNo, txtModeltype, txtbrand;
    JComboBox<String> customerIdBox;
    JButton saveBtn;

    public VehicleForm() {
        setTitle("Vehicle Registration");
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel vehicleNoLabel = new JLabel("Vehicle Number:");
        vehicleNoLabel.setBounds(50, 50, 120, 25);
        add(vehicleNoLabel);

        txtVehicleNo = new JTextField();
        txtVehicleNo.setBounds(180, 50, 150, 25);
        add(txtVehicleNo);

        JLabel modelLabel = new JLabel("Model Type:");
        modelLabel.setBounds(50, 90, 120, 25);
        add(modelLabel);

        txtModeltype = new JTextField();
        txtModeltype.setBounds(180, 90, 150, 25);
        add(txtModeltype);

        JLabel typeLabel = new JLabel("Brand:");
        typeLabel.setBounds(50, 130, 120, 25);
        add(typeLabel);

        txtbrand = new JTextField();
        txtbrand.setBounds(180, 130, 150, 25);
        add(txtbrand);

        JLabel customerIdLabel = new JLabel("Customer ID:");
        customerIdLabel.setBounds(50, 170, 120, 25);
        add(customerIdLabel);

        customerIdBox = new JComboBox<>();
        customerIdBox.setBounds(180, 170, 150, 25);
        add(customerIdBox);

        loadCustomerIds();

        saveBtn = new JButton("Save");
        saveBtn.setBounds(150, 220, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveVehicle());

        setVisible(true);
    }

    private void loadCustomerIds() {
        String sql = "SELECT customer_id FROM Customer ORDER BY customer_id";
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                customerIdBox.addItem(rs.getString("customer_id"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading Customer IDs: " + e.getMessage());
        }
    }

    private void saveVehicle() {
        String vehicleNo = txtVehicleNo.getText().trim();
        String modeltype = txtModeltype.getText().trim();
        String brand = txtbrand.getText().trim();
        String customerId = (String) customerIdBox.getSelectedItem();

        if (customerId == null || vehicleNo.isEmpty() || modeltype.isEmpty() || brand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields and select a Customer ID.");
            return;
        }

        String sql = "INSERT INTO Vehicle(customer_id, vehicle_number, model_type, brand) VALUES(?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, Integer.parseInt(customerId));
            pst.setString(2, vehicleNo);
            pst.setString(3, modeltype);
            pst.setString(4, brand);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle saved successfully!");
            txtVehicleNo.setText("");
            txtModeltype.setText("");
            txtbrand.setText("");
            if (customerIdBox.getItemCount() > 0) {
                customerIdBox.setSelectedIndex(-1);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
