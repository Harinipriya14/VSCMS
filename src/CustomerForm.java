import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class CustomerForm extends JFrame {
    JTextField txtName, txtEmail, txtPhone, txtAddress;
    JButton saveBtn;

    public CustomerForm() {
        setTitle("Customer Registration");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 50, 100, 25);
        add(nameLabel);

        txtName = new JTextField();
        txtName.setBounds(150, 50, 180, 25);
        add(txtName);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 90, 100, 25);
        add(emailLabel);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 90, 180, 25);
        add(txtEmail);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(50, 130, 100, 25);
        add(phoneLabel);

        txtPhone = new JTextField();
        txtPhone.setBounds(150, 130, 180, 25);
        add(txtPhone);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setBounds(50, 170, 100, 25);
        add(addressLabel);

        txtAddress = new JTextField();
        txtAddress.setBounds(150, 170, 180, 25);
        add(txtAddress);

        saveBtn = new JButton("Save");
        saveBtn.setBounds(150, 210, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveCustomer());

        setVisible(true);
    }

    private void saveCustomer() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String address = txtAddress.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Phone are required.");
            return;
        }

        String sql = "INSERT INTO Customer(name, phone, email, address) VALUES(?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, email);
            pst.setString(4, address);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer saved successfully!");
            txtName.setText("");
            txtEmail.setText("");
            txtPhone.setText("");
            txtAddress.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
