import javax.swing.*;
import java.awt.*;
import java.io.File;

public class VSCMSDashboard extends JFrame {

    JButton customerBtn, vehicleBtn, mechanicBtn, serviceBtn, sparePartsBtn, billingBtn, viewBtn;

    public VSCMSDashboard() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 2, 10, 10));
        panel.setBackground(new Color(255, 228, 235));

        JLabel idLabel = new JLabel("Admin ID:");
        idLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JTextField idField = new JTextField();
        idField.setHorizontalAlignment(JTextField.CENTER);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPasswordField passField = new JPasswordField();
        passField.setHorizontalAlignment(JTextField.CENTER);

        idField.addActionListener(e -> passField.requestFocus());

        JCheckBox showPassword = new JCheckBox("Show Password");
        showPassword.setBackground(new Color(255, 228, 235));
        showPassword.addActionListener(e -> passField.setEchoChar(showPassword.isSelected() ? (char) 0 : '*'));

        panel.add(idLabel);
        panel.add(idField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(new JLabel(""));
        panel.add(showPassword);

        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Cancel");

        okBtn.setBackground(new Color(144, 238, 144));
        cancelBtn.setBackground(new Color(139, 0, 0));
        okBtn.setForeground(Color.BLACK);
        cancelBtn.setForeground(Color.WHITE);
        okBtn.setFocusPainted(false);
        cancelBtn.setFocusPainted(false);

        JDialog dialog = new JDialog((Frame) null, "Admin Login", true);
        dialog.setSize(350, 220);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(null);

        JPanel btnPanel = new JPanel();
        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(okBtn);

        String expectedAdminId = DBConnection.getProperty("admin.user", "admin");
        String expectedPassword = DBConnection.getProperty("admin.password", "1234");
        final boolean[] isValid = {false};

        okBtn.addActionListener(e -> {
            String adminId = idField.getText().trim();
            String password = new String(passField.getPassword());

            if (adminId.equals(expectedAdminId) && password.equals(expectedPassword)) {
                isValid[0] = true;
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid credentials!");
            }
        });

        cancelBtn.addActionListener(e -> {
            dialog.dispose();
            System.exit(0);
        });

        dialog.setVisible(true);

        if (!isValid[0]) {
            System.exit(0);
        }

        setTitle("VSCMS - Vehicle Service Center Management");
        setSize(1200, 900);
        setLayout(null);
        setLocationRelativeTo(null);

        Container background;
        String bgPath = DBConnection.getProperty("dashboard.bg", "");
        File bgFile = bgPath.isBlank() ? null : new File(bgPath);
        if (bgFile != null && bgFile.exists()) {
            JLabel bgLabel = new JLabel(new ImageIcon(bgFile.getAbsolutePath()));
            bgLabel.setBounds(0, 0, 1200, 900);
            bgLabel.setLayout(null);
            setContentPane(bgLabel);
            background = bgLabel;
        } else {
            JPanel bgPanel = new JPanel(null);
            bgPanel.setBackground(new Color(255, 240, 245));
            setContentPane(bgPanel);
            background = bgPanel;
        }

        JLabel mainHeading = new JLabel("VSCMS - Vehicle Service Center Management System", JLabel.CENTER);
        mainHeading.setBounds(0, 20, 1200, 40);
        mainHeading.setFont(new Font("Times New Roman", Font.BOLD, 35));
        mainHeading.setForeground(Color.BLACK);
        background.add(mainHeading);

        JLabel titleLabel = new JLabel("DASHBOARD", JLabel.CENTER);
        titleLabel.setBounds(0, 70, 1200, 40);
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 28));
        background.add(titleLabel);

        Color btnColor = new Color(255, 182, 193);

        customerBtn = new JButton("CUSTOMER REGISTRATION");
        vehicleBtn = new JButton("VEHICLE REGISTRATION");
        mechanicBtn = new JButton("MECHANIC REGISTRATION");
        serviceBtn = new JButton("ADD SERVICE");
        sparePartsBtn = new JButton("ADD SPARE PARTS");
        billingBtn = new JButton("GENERATE BILLING");
        viewBtn = new JButton("VIEW DETAILS");

        JButton[] buttons = {
            customerBtn, vehicleBtn,
            mechanicBtn, serviceBtn,
            sparePartsBtn, billingBtn
        };

        for (JButton btn : buttons) {
            btn.setBackground(btnColor);
            btn.setFont(new Font("Arial", Font.BOLD, 16));
            btn.setFocusPainted(false);
        }

        viewBtn.setBackground(new Color(255, 160, 180));
        viewBtn.setFont(new Font("Arial", Font.BOLD, 16));
        viewBtn.setFocusPainted(false);

        int x1 = 200, x2 = 700;
        int y = 200, gap = 100, width = 300, height = 60;

        customerBtn.setBounds(x1, y, width, height);
        vehicleBtn.setBounds(x2, y, width, height);

        mechanicBtn.setBounds(x1, y + gap, width, height);
        serviceBtn.setBounds(x2, y + gap, width, height);

        sparePartsBtn.setBounds(x1, y + 2 * gap, width, height);
        billingBtn.setBounds(x2, y + 2 * gap, width, height);

        viewBtn.setBounds(450, y + 3 * gap, width, height);

        background.add(customerBtn);
        background.add(vehicleBtn);
        background.add(mechanicBtn);
        background.add(serviceBtn);
        background.add(sparePartsBtn);
        background.add(billingBtn);
        background.add(viewBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(1050, 20, 120, 35);
        logoutBtn.setBackground(new Color(255, 99, 71));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setFocusPainted(false);
        background.add(logoutBtn);

        customerBtn.addActionListener(e -> new CustomerForm());
        vehicleBtn.addActionListener(e -> new VehicleForm());
        mechanicBtn.addActionListener(e -> new MechanicForm());
        serviceBtn.addActionListener(e -> new ServiceForm());
        sparePartsBtn.addActionListener(e -> new SparePartsForm());
        billingBtn.addActionListener(e -> new BillingForm());
        viewBtn.addActionListener(e -> new ViewDetailsForm());

        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new VSCMSDashboard();
    }
}
