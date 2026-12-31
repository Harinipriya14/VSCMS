import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SparePartsForm extends JFrame {

    JTextField txtPartName, txtQuantity, txtPrice;
    JComboBox<String> serviceIdBox;
    JButton saveBtn;

    public SparePartsForm() {
        setTitle("Add Spare Parts");
        setSize(450, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel partNameLabel = new JLabel("Part Name:");
        partNameLabel.setBounds(50, 90, 100, 25);
        add(partNameLabel);

        txtPartName = new JTextField();
        txtPartName.setBounds(180, 90, 180, 25);
        add(txtPartName);

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setBounds(50, 130, 100, 25);
        add(quantityLabel);

        txtQuantity = new JTextField();
        txtQuantity.setBounds(180, 130, 180, 25);
        add(txtQuantity);

        JLabel priceLabel = new JLabel("Cost:");
        priceLabel.setBounds(50, 170, 100, 25);
        add(priceLabel);

        txtPrice = new JTextField();
        txtPrice.setBounds(180, 170, 180, 25);
        add(txtPrice);

        JLabel serviceIdLabel = new JLabel("Service ID:");
        serviceIdLabel.setBounds(50, 210, 100, 25);
        add(serviceIdLabel);

        serviceIdBox = new JComboBox<>();
        serviceIdBox.setBounds(180, 210, 180, 25);
        add(serviceIdBox);

        loadServiceIds();

        saveBtn = new JButton("Save");
        saveBtn.setBounds(180, 250, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveSparePart());

        setVisible(true);
    }

    private void loadServiceIds() {
        String sql = "SELECT service_id FROM Service ORDER BY service_id";
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                serviceIdBox.addItem(rs.getString("service_id"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading Service IDs: " + e.getMessage());
        }
    }

    private void saveSparePart() {
        String partName = txtPartName.getText().trim();
        String quantityText = txtQuantity.getText().trim();
        String costText = txtPrice.getText().trim();
        String serviceId = (String) serviceIdBox.getSelectedItem();

        if (serviceId == null || partName.isEmpty() || quantityText.isEmpty() || costText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields and select a Service ID.");
            return;
        }

        int quantity;
        BigDecimal cost;
        try {
            quantity = Integer.parseInt(quantityText);
            cost = new BigDecimal(costText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer and Cost must be a valid number.");
            return;
        }

        String sql = "INSERT INTO SpareParts(service_id, part_name, quantity, cost) VALUES(?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, Integer.parseInt(serviceId));
            pst.setString(2, partName);
            pst.setInt(3, quantity);
            pst.setBigDecimal(4, cost);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Spare part added successfully!");
            txtPartName.setText("");
            txtQuantity.setText("");
            txtPrice.setText("");
            if (serviceIdBox.getItemCount() > 0) {
                serviceIdBox.setSelectedIndex(-1);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
