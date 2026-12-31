import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class BillingForm extends JFrame {

    JTextField txtBillId, txtAmount, txtStatus, txtBillDate;
    JComboBox<String> serviceIdBox;
    JButton saveBtn;

    public BillingForm() {
        setTitle("Generate Billing");
        setSize(470, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel billIdLabel = new JLabel("Bill ID (Optional):");
        billIdLabel.setBounds(50, 50, 160, 25);
        add(billIdLabel);

        txtBillId = new JTextField();
        txtBillId.setBounds(220, 50, 180, 25);
        add(txtBillId);

        JLabel serviceIdLabel = new JLabel("Service ID:");
        serviceIdLabel.setBounds(50, 90, 160, 25);
        add(serviceIdLabel);

        serviceIdBox = new JComboBox<>();
        serviceIdBox.setBounds(220, 90, 180, 25);
        add(serviceIdBox);

        loadServiceIds();

        JLabel amountLabel = new JLabel("Total Amount:");
        amountLabel.setBounds(50, 130, 160, 25);
        add(amountLabel);

        txtAmount = new JTextField();
        txtAmount.setBounds(220, 130, 180, 25);
        add(txtAmount);

        JLabel statusLabel = new JLabel("Status of Payment:");
        statusLabel.setBounds(50, 170, 160, 25);
        add(statusLabel);

        txtStatus = new JTextField();
        txtStatus.setBounds(220, 170, 180, 25);
        add(txtStatus);

        JLabel billDateLabel = new JLabel("Bill Date (YYYY-MM-DD):");
        billDateLabel.setBounds(50, 210, 165, 25);
        add(billDateLabel);

        txtBillDate = new JTextField();
        txtBillDate.setBounds(220, 210, 180, 25);
        add(txtBillDate);

        saveBtn = new JButton("Save");
        saveBtn.setBounds(185, 255, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveBilling());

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

    private void saveBilling() {
        String billIdText = txtBillId.getText().trim();
        String serviceId = (String) serviceIdBox.getSelectedItem();
        String amountText = txtAmount.getText().trim();
        String status = txtStatus.getText().trim();
        String billDateText = txtBillDate.getText().trim();

        if (serviceId == null || amountText.isEmpty() || status.isEmpty() || billDateText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill Service ID, Total Amount, Status, and Bill Date.");
            return;
        }

        BigDecimal amount;
        Date billDate;
        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Total Amount must be a valid number.");
            return;
        }

        try {
            billDate = Date.valueOf(billDateText);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (billIdText.isEmpty()) {
                String sql = "INSERT INTO Billing(service_id, total_amount, status, bill_date) VALUES(?, ?, ?, ?)";
                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setInt(1, Integer.parseInt(serviceId));
                    pst.setBigDecimal(2, amount);
                    pst.setString(3, status);
                    pst.setDate(4, billDate);
                    pst.executeUpdate();
                }
            } else {
                int billId;
                try {
                    billId = Integer.parseInt(billIdText);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Bill ID must be an integer or left blank for auto-generation.");
                    return;
                }
                String sql = "INSERT INTO Billing(bill_id, service_id, total_amount, status, bill_date) VALUES(?, ?, ?, ?, ?)";
                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setInt(1, billId);
                    pst.setInt(2, Integer.parseInt(serviceId));
                    pst.setBigDecimal(3, amount);
                    pst.setString(4, status);
                    pst.setDate(5, billDate);
                    pst.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(this, "Billing saved successfully!");
            txtBillId.setText("");
            txtAmount.setText("");
            txtStatus.setText("");
            txtBillDate.setText("");
            if (serviceIdBox.getItemCount() > 0) {
                serviceIdBox.setSelectedIndex(-1);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
