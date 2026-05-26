import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginRegisterUI extends JFrame {
    private JTextField emailField, nameField, regEmailField;
    private JPasswordField passField, regPassField;
    private JComboBox<String> roleBox, deptBox;
    private JLabel deptLabel;
    private UserDAO userDAO = new UserDAO();

    public LoginRegisterUI() {
        setTitle("Hastane Otomasyonu - Giriş / Kayıt");
        setSize(440, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JTabbedPane tabbedPane = new JTabbedPane();

        // =========== GİRİŞ PANELİ ===========
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 4, 6, 4);

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel loginBaslik = new JLabel("Sisteme Giriş Yapın", SwingConstants.CENTER);
        loginBaslik.setFont(new Font("Arial", Font.BOLD, 16));
        loginBaslik.setForeground(new Color(41, 128, 185));
        loginPanel.add(loginBaslik, gc);

        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0.3;
        loginPanel.add(new JLabel("E-posta:"), gc);
        gc.gridx = 1; gc.weightx = 0.7;
        emailField = new JTextField(18);
        loginPanel.add(emailField, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0.3;
        loginPanel.add(new JLabel("Şifre:"), gc);
        gc.gridx = 1; gc.weightx = 0.7;
        passField = new JPasswordField(18);
        loginPanel.add(passField, gc);

        // Şifreyi göster/gizle checkbox
        gc.gridx = 1; gc.gridy = 3;
        JCheckBox sifreGosterLogin = new JCheckBox("Şifreyi Göster");
        sifreGosterLogin.setFocusPainted(false);
        sifreGosterLogin.addActionListener(e ->
            passField.setEchoChar(sifreGosterLogin.isSelected() ? (char) 0 : '•'));
        loginPanel.add(sifreGosterLogin, gc);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        gc.insets = new Insets(12, 4, 4, 4);
        JButton loginButton = new JButton("Giriş Yap");
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 13));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginPanel.add(loginButton, gc);

        tabbedPane.addTab("🔑 Giriş Yap", loginPanel);

        // =========== KAYIT PANELİ ===========
        JPanel registerPanel = new JPanel(new GridBagLayout());
        registerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gc2 = new GridBagConstraints();
        gc2.fill = GridBagConstraints.HORIZONTAL;
        gc2.insets = new Insets(5, 4, 5, 4);

        gc2.gridx = 0; gc2.gridy = 0; gc2.gridwidth = 2;
        JLabel regBaslik = new JLabel("Yeni Hesap Oluşturun", SwingConstants.CENTER);
        regBaslik.setFont(new Font("Arial", Font.BOLD, 16));
        regBaslik.setForeground(new Color(39, 174, 96));
        registerPanel.add(regBaslik, gc2);

        gc2.gridwidth = 1;
        gc2.gridx = 0; gc2.gridy = 1; gc2.weightx = 0.35;
        registerPanel.add(new JLabel("Ad Soyad:"), gc2);
        gc2.gridx = 1; gc2.weightx = 0.65;
        nameField = new JTextField(16);
        registerPanel.add(nameField, gc2);

        gc2.gridx = 0; gc2.gridy = 2; gc2.weightx = 0.35;
        registerPanel.add(new JLabel("E-posta:"), gc2);
        gc2.gridx = 1; gc2.weightx = 0.65;
        regEmailField = new JTextField(16);
        registerPanel.add(regEmailField, gc2);

        gc2.gridx = 0; gc2.gridy = 3; gc2.weightx = 0.35;
        registerPanel.add(new JLabel("Şifre:"), gc2);
        gc2.gridx = 1; gc2.weightx = 0.65;
        regPassField = new JPasswordField(16);
        registerPanel.add(regPassField, gc2);

        // Şifreyi göster/gizle checkbox
        gc2.gridx = 1; gc2.gridy = 4;
        JCheckBox sifreGosterReg = new JCheckBox("Şifreyi Göster");
        sifreGosterReg.setFocusPainted(false);
        sifreGosterReg.addActionListener(e ->
            regPassField.setEchoChar(sifreGosterReg.isSelected() ? (char) 0 : '•'));
        registerPanel.add(sifreGosterReg, gc2);

        gc2.gridx = 0; gc2.gridy = 5; gc2.weightx = 0.35;
        registerPanel.add(new JLabel("Rol Seçin:"), gc2);
        gc2.gridx = 1; gc2.weightx = 0.65;
        String[] roles = {"HASTA", "DOKTOR", "ADMIN"};
        roleBox = new JComboBox<>(roles);
        registerPanel.add(roleBox, gc2);

        gc2.gridx = 0; gc2.gridy = 6; gc2.weightx = 0.35;
        deptLabel = new JLabel("Poliklinik:");
        registerPanel.add(deptLabel, gc2);
        gc2.gridx = 1; gc2.weightx = 0.65;
        String[] departments = {"Göz Hastalıkları", "Dahiliye", "Kardiyoloji",
                "Nöroloji", "Çocuk Sağlığı", "Ortopedi", "Dermatoloji"};
        deptBox = new JComboBox<>(departments);
        deptBox.setEnabled(false);
        registerPanel.add(deptBox, gc2);

        gc2.gridx = 0; gc2.gridy = 7; gc2.gridwidth = 2;
        gc2.insets = new Insets(12, 4, 4, 4);
        JButton registerButton = new JButton("Kayıt Ol");
        registerButton.setBackground(new Color(39, 174, 96));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 13));
        registerButton.setFocusPainted(false);
        registerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerPanel.add(registerButton, gc2);

        tabbedPane.addTab("📝 Kayıt Ol", registerPanel);
        add(tabbedPane);

        // =========== AKSİYONLAR ===========

        // Rol değişince poliklinik alanını aç/kapat
        roleBox.addActionListener(e ->
            deptBox.setEnabled("DOKTOR".equals(roleBox.getSelectedItem())));

        // Kayıt Ol butonu
        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = regEmailField.getText().trim();
            String password = new String(regPassField.getPassword());
            String role = (String) roleBox.getSelectedItem();
            String department = "DOKTOR".equals(role) ? (String) deptBox.getSelectedItem() : null;

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun!", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir e-posta adresi giriniz!", "Hatalı Format", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this, "Şifre en az 4 karakter olmalıdır!", "Zayıf Şifre", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (userDAO.emailMevcutMu(email)) {
                JOptionPane.showMessageDialog(this, "Bu e-posta adresi zaten sistemde kayıtlı!", "Mükerrer Kayıt", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = userDAO.registerUser(name, email, password, role, department);
            if (success) {
                JOptionPane.showMessageDialog(this, "Kayıt başarılı! Giriş yapabilirsiniz.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                regEmailField.setText("");
                regPassField.setText("");
                tabbedPane.setSelectedIndex(0); // Giriş sekmesine geç
            } else {
                JOptionPane.showMessageDialog(this, "Kayıt işlemi başarısız! Lütfen tekrar deneyin.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Giriş Yap butonu
        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "E-posta ve şifre alanlarını doldurun!", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            User loggedInUser = userDAO.loginUser(email, password);
            if (loggedInUser != null) {
                dispose();
                switch (loggedInUser.getRole()) {
                    case "HASTA"  -> new PatientDashboard(loggedInUser).setVisible(true);
                    case "DOKTOR" -> new DoctorDashboard(loggedInUser).setVisible(true);
                    case "ADMIN"  -> new AdminDashboard(loggedInUser).setVisible(true);
                    default -> JOptionPane.showMessageDialog(null, "Bilinmeyen kullanıcı rolü: " + loggedInUser.getRole());
                }
            } else {
                JOptionPane.showMessageDialog(this, "E-posta veya şifre hatalı!", "Giriş Başarısız", JOptionPane.ERROR_MESSAGE);
                passField.setText("");
            }
        });

        // Enter tuşuyla giriş
        passField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) loginButton.doClick();
            }
        });
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginRegisterUI().setVisible(true));
    }
}
