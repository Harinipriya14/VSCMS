import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class MechanicForm extends JFrame {
    JTextField txtName, txtPhone, txtExpertise;
    JButton saveBtn;

    public MechanicForm() {
        setTitle("Mechanic Registration");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 50, 100, 25);
        add(nameLabel);

        txtName = new JTextField();
        txtName.setBounds(150, 50, 180, 25);
        add(txtName);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(50, 90, 100, 25);
        add(phoneLabel);

        txtPhone = new JTextField();
        txtPhone.setBounds(150, 90, 180, 25);
        add(txtPhone);

        JLabel expertiseLabel = new JLabel("Specialization:");
        expertiseLabel.setBounds(50, 130, 100, 25);
        add(expertiseLabel);

        txtExpertise = new JTextField();
        txtExpertise.setBounds(150, 130, 180, 25);
        add(txtExpertise);

        saveBtn = new JButton("Save");
        saveBtn.setBounds(150, 180, 100, 30);
        saveBtn.setBackground(new Color(144, 238, 144));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setOpaque(true);
        saveBtn.setContentAreaFilled(true);
        saveBtn.setFocusPainted(false);
        add(saveBtn);

        saveBtn.addActionListener(e -> saveMechanic());

        setVisible(true);
    }

    private void saveMechanic() {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String expertise = txtExpertise.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || expertise.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        String sql = "INSERT INTO Mechanic(name, phone, expertise) VALUES(?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, expertise);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Mechanic saved successfully!");
            txtName.setText("");
            txtPhone.setText("");
            txtExpertise.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
