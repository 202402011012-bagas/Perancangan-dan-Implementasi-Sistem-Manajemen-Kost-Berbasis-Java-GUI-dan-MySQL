package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginGUI extends JFrame {

    // Komponen dijadikan field agar bisa diakses di seluruh class
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginGUI() {
        setTitle("⭐ Login Manajemen Kost");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null); // Menggunakan Absolute Layout
        setResizable(false);

        // Warna Latar Belakang (Dark Blue Grey)
        getContentPane().setBackground(new Color(44, 62, 80));

        // --- Label Judul ---
        JLabel lblHeader = new JLabel("USER LOGIN", SwingConstants.CENTER);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));
        lblHeader.setBounds(0, 30, 400, 30);
        add(lblHeader);

        // --- Input Username ---
        JLabel lblUser = new JLabel("Username:");
        lblUser.setForeground(new Color(189, 195, 199));
        lblUser.setBounds(50, 100, 100, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(50, 130, 300, 35);
        txtUser.setBackground(new Color(52, 73, 94));
        txtUser.setForeground(Color.WHITE);
        txtUser.setCaretColor(Color.WHITE);
        txtUser.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185)));
        add(txtUser);

        // --- Input Password ---
        JLabel lblPass = new JLabel("Password:");
        lblPass.setForeground(new Color(189, 195, 199));
        lblPass.setBounds(50, 180, 100, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(50, 210, 300, 35);
        txtPass.setBackground(new Color(52, 73, 94));
        txtPass.setForeground(Color.WHITE);
        txtPass.setCaretColor(Color.WHITE);
        txtPass.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185)));
        add(txtPass);

        // --- Tombol Login ---
        btnLogin = new JButton("MASUK");
        btnLogin.setBounds(50, 290, 300, 40);
        btnLogin.setBackground(new Color(46, 204, 113)); // Warna Hijau
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        add(btnLogin);

        // --- Event Handling ---
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUser.getText();
                String password = new String(txtPass.getPassword());

                // Contoh Validasi Sederhana
                if (username.equals("syafiq") && password.equals("123")) {
                    JOptionPane.showMessageDialog(null, "Login Berhasil!");
                } else {
                    JOptionPane.showMessageDialog(null, "Username/Password Salah!",
                            "Gagal Login", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // Main Method untuk menjalankan program
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginGUI().setVisible(true);
        });
    }
}