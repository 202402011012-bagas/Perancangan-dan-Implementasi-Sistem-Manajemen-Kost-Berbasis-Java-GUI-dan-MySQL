package com.bagas.manajemenkost;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class AppManajemenKost extends JFrame {

    // ===== DATABASE =====
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_kost";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private Connection conn;

    // ===== UI =====
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField txtNomor, txtPenyewa, txtHarga;
    private JComboBox<String> cbStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    private ArrayList<Integer> idStorage = new ArrayList<>();
    private int selectedId = -1;

    public AppManajemenKost() {
        setTitle("Sistem Manajemen Kost");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        connectDB();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(loginPanel(), "login");
        mainPanel.add(crudPanel(), "crud");

        add(mainPanel);
    }

    // ================= DATABASE =================
    private void connectDB() {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("Database terhubung");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal konek database!\n" + e.getMessage());
        }
    }

    // ================= LOGIN =================
    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(44, 62, 80));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("LOGIN ADMIN KOST", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(title, g);

        g.gridwidth = 1; g.gridy++;
        card.add(new JLabel("Username"), g);
        JTextField user = new JTextField(15);
        g.gridx = 1;
        card.add(user, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Password"), g);
        JPasswordField pass = new JPasswordField(15);
        g.gridx = 1;
        card.add(pass, g);

        JButton login = new JButton("LOGIN");
        styleBtn(login, new Color(52, 152, 219));
        g.gridx = 0; g.gridy++; g.gridwidth = 2;
        card.add(login, g);

        login.addActionListener(e -> {
            if (user.getText().equals("admin")
                    && new String(pass.getPassword()).equals("admin123")) {
                loadData();
                cardLayout.show(mainPanel, "crud");
            } else {
                JOptionPane.showMessageDialog(this, "Login gagal!");
            }
        });

        panel.add(card);
        return panel;
    }

    // ================= CRUD =================
    private JPanel crudPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // HEADER
        JPanel top = new JPanel(new BorderLayout());
        JLabel header = new JLabel("MANAJEMEN DATA KAMAR", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setOpaque(true);
        header.setBackground(new Color(52, 152, 219));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 50));

        JButton logout = new JButton("Keluar");
        styleBtn(logout, new Color(231, 76, 60));
        logout.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        top.add(header, BorderLayout.CENTER);
        top.add(logout, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        // FORM INPUT
        JPanel form = new JPanel(null);
        form.setPreferredSize(new Dimension(0, 200));

        JLabel l1 = new JLabel("Nomor Kamar");
        l1.setBounds(30, 20, 120, 25);
        txtNomor = new JTextField();
        txtNomor.setBounds(160, 20, 200, 25);

        JLabel lP = new JLabel("Penyewa");
        lP.setBounds(380, 20, 120, 25);
        txtPenyewa = new JTextField();
        txtPenyewa.setBounds(450, 20, 200, 25);

        JLabel l2 = new JLabel("Harga (Rp)");
        l2.setBounds(30, 60, 120, 25);
        txtHarga = new JTextField();
        txtHarga.setBounds(160, 60, 200, 25);

        JLabel l3 = new JLabel("Status");
        l3.setBounds(380, 60, 120, 25);
        cbStatus = new JComboBox<>(new String[]{"Kosong", "Terisi"});
        cbStatus.setBounds(450, 60, 200, 25);

        JButton simpan = new JButton("Simpan");
        JButton update = new JButton("Update");
        JButton hapus = new JButton("Hapus");

        simpan.setBounds(700, 20, 120, 30);
        update.setBounds(700, 60, 120, 30);
        hapus.setBounds(700, 100, 120, 30);

        styleBtn(simpan, new Color(46, 204, 113));
        styleBtn(update, new Color(241, 196, 15));
        styleBtn(hapus, new Color(231, 76, 60));

        form.add(l1); form.add(txtNomor);
        form.add(lP); form.add(txtPenyewa);
        form.add(l2); form.add(txtHarga);
        form.add(l3); form.add(cbStatus);
        form.add(simpan); form.add(update); form.add(hapus);

        panel.add(form, BorderLayout.CENTER);

        // TABLE
        tableModel = new DefaultTableModel(
                new String[]{"NO KAMAR", "PENYEWA", "HARGA", "STATUS"}, 0);
        table = new JTable(tableModel);
        centerTable(table);
        panel.add(new JScrollPane(table), BorderLayout.SOUTH);

        // EVENT
        simpan.addActionListener(e -> simpanData());
        update.addActionListener(e -> updateData());
        hapus.addActionListener(e -> hapusData());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                selectedId = idStorage.get(row);
                txtNomor.setText(table.getValueAt(row, 0).toString());
                txtPenyewa.setText(table.getValueAt(row, 1).toString());
                txtHarga.setText(table.getValueAt(row, 2).toString()
                        .replace("Rp.", "").replace(".", ""));
                cbStatus.setSelectedItem(table.getValueAt(row, 3));
            }
        });

        return panel;
    }

    // ================= CRUD LOGIC =================
    private void simpanData() {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO kamar VALUES (NULL,?,?,?,?)");
            ps.setString(1, txtNomor.getText());
            ps.setString(2, txtPenyewa.getText());
            ps.setDouble(3, Double.parseDouble(txtHarga.getText()));
            ps.setString(4, cbStatus.getSelectedItem().toString());
            ps.executeUpdate();
            loadData();
            reset();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Input tidak valid!");
        }
    }

    private void updateData() {
        if (selectedId == -1) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE kamar SET nomor_kamar=?, penyewa=?, harga=?, status=? WHERE id=?");
            ps.setString(1, txtNomor.getText());
            ps.setString(2, txtPenyewa.getText());
            ps.setDouble(3, Double.parseDouble(txtHarga.getText()));
            ps.setString(4, cbStatus.getSelectedItem().toString());
            ps.setInt(5, selectedId);
            ps.executeUpdate();
            loadData();
            reset();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hapusData() {
        if (selectedId == -1) return;
        try {
            conn.createStatement()
                    .executeUpdate("DELETE FROM kamar WHERE id=" + selectedId);
            loadData();
            reset();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        idStorage.clear();
        try {
            ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT * FROM kamar");
            while (rs.next()) {
                idStorage.add(rs.getInt("id"));
                tableModel.addRow(new Object[]{
                        rs.getString("nomor_kamar"),
                        rs.getString("penyewa"),
                        formatRupiah(rs.getDouble("harga")),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void reset() {
        txtNomor.setText("");
        txtPenyewa.setText("");
        txtHarga.setText("");
        selectedId = -1;
        table.clearSelection();
    }

    // ================= UTIL =================
    private String formatRupiah(double n) {
        return "Rp." + String.format("%,.0f", n).replace(",", ".");
    }

    private void styleBtn(JButton b, Color c) {
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    private void centerTable(JTable t) {
        DefaultTableCellRenderer c = new DefaultTableCellRenderer();
        c.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(c);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AppManajemenKost().setVisible(true));
    }
}
