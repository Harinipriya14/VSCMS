import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.Set;

public class ViewDetailsForm extends JFrame {

    private static final Set<String> ALLOWED_TABLES = Set.of(
        "Customer", "Vehicle", "Mechanic", "Service", "SpareParts", "Billing"
    );

    JTable table;
    DefaultTableModel model;

    public ViewDetailsForm() {
        setTitle("View Details - VSCMS");
        setSize(1200, 900);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(new Color(255, 228, 235));

        JButton backBtn = new JButton("← Back");
        backBtn.setBounds(40, 22, 120, 35);
        backBtn.setBackground(new Color(255, 160, 180));
        backBtn.setForeground(Color.BLACK);
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> dispose());
        add(backBtn);

        JLabel title = new JLabel("View Database Details", JLabel.CENTER);
        title.setBounds(180, 20, 840, 40);
        title.setFont(new Font("Times New Roman", Font.BOLD, 28));
        add(title);

        JButton customerBtn = new JButton("Customer");
        JButton vehicleBtn = new JButton("Vehicle");
        JButton mechanicBtn = new JButton("Mechanic");
        JButton serviceBtn = new JButton("Service");
        JButton sparePartsBtn = new JButton("Spare Parts");
        JButton billingBtn = new JButton("Billing");

        Color btnColor = new Color(255, 182, 193);
        JButton[] btns = {customerBtn, vehicleBtn, mechanicBtn, serviceBtn, sparePartsBtn, billingBtn};

        int x = 100;
        int btnWidth = 150;
        int gap = 20;
        for (JButton btn : btns) {
            btn.setBounds(x, 100, btnWidth, 40);
            btn.setBackground(btnColor);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setFocusPainted(false);
            add(btn);
            x += btnWidth + gap;
        }

        model = new DefaultTableModel();
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(100, 180, 1000, 600);
        add(scrollPane);

        customerBtn.addActionListener(e -> loadData("Customer"));
        vehicleBtn.addActionListener(e -> loadData("Vehicle"));
        mechanicBtn.addActionListener(e -> loadData("Mechanic"));
        serviceBtn.addActionListener(e -> loadData("Service"));
        sparePartsBtn.addActionListener(e -> loadData("SpareParts"));
        billingBtn.addActionListener(e -> loadData("Billing"));

        setVisible(true);
    }

    void loadData(String tableName) {
        if (!ALLOWED_TABLES.contains(tableName)) {
            JOptionPane.showMessageDialog(this, "Invalid table name: " + tableName);
            return;
        }

        String sql = "SELECT * FROM " + tableName;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            for (int i = 1; i <= colCount; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }
}
