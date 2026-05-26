import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private User admin;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private UserDAO userDAO = new UserDAO();

    // İstatistik etiketleri
    private JLabel hastaLabel, doktorLabel, adminLabel, toplamLabel;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Sistem Yönetim Paneli - " + admin.getName());
        setSize(700, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ÜST PANEL: Başlık
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(44, 62, 80));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("🛠 Sistem Kullanıcı Yönetim Merkezi");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JLabel adminInfo = new JLabel("👤 " + admin.getName());
        adminInfo.setForeground(new Color(174, 182, 191));
        adminInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        topPanel.add(adminInfo, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // İSTATİSTİK PANEL
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        hastaLabel  = istatistikKart("Hasta",  new Color(52, 152, 219));
        doktorLabel = istatistikKart("Doktor", new Color(39, 174, 96));
        adminLabel  = istatistikKart("Admin",  new Color(155, 89, 182));
        toplamLabel = istatistikKart("Toplam", new Color(230, 126, 34));

        statsPanel.add(hastaLabel);
        statsPanel.add(doktorLabel);
        statsPanel.add(adminLabel);
        statsPanel.add(toplamLabel);
        add(statsPanel, BorderLayout.PAGE_START); // NORTH'un hemen altına

        // ORTA: Kullanıcı Tablosu
        String[] columnNames = {"ID", "Ad Soyad", "E-posta", "Rol"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(tableModel);
        userTable.setRowHeight(22);
        userTable.setSelectionBackground(new Color(231, 76, 60, 80));
        userTable.getColumnModel().getColumn(0).setMaxWidth(50);
        userTable.getColumnModel().getColumn(3).setMaxWidth(80);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Sistemde Kayıtlı Tüm Kullanıcılar"));
        add(scrollPane, BorderLayout.CENTER);

        // ALT: Butonlar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton deleteButton = new JButton("🗑 Seçili Kullanıcıyı Sil");
        JButton refreshButton = new JButton("🔄 Listeyi Yenile");
        JButton logoutButton = new JButton("🚪 Çıkış Yap");

        deleteButton.setBackground(new Color(231, 76, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        logoutButton.setFocusPainted(false);

        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshUserList();

        // Kullanıcı Silme (cascade ile randevuları da siler)
        deleteButton.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Silmek istediğiniz kullanıcıyı seçin!", "Seçim Yapılmadı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int userId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            String userName = tableModel.getValueAt(row, 1).toString();
            String userRole = tableModel.getValueAt(row, 3).toString();

            if (userId == admin.getId()) {
                JOptionPane.showMessageDialog(this, "Kendi hesabınızı silemezsiniz!", "İşlem Engellendi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String uyariMesaji = userName + " (" + userRole + ") adlı kullanıcıyı ve tüm randevularını silmek istediğinize emin misiniz?";
            int onay = JOptionPane.showConfirmDialog(this, uyariMesaji, "Silme Onayı", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (onay == JOptionPane.YES_OPTION) {
                if (userDAO.deleteUser(userId)) {
                    JOptionPane.showMessageDialog(this, userName + " başarıyla silindi.", "Silindi", JOptionPane.INFORMATION_MESSAGE);
                    refreshUserList();
                } else {
                    JOptionPane.showMessageDialog(this, "Silme işlemi başarısız!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshButton.addActionListener(e -> refreshUserList());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginRegisterUI().setVisible(true);
        });
    }

    /** Renkli istatistik kartı oluşturur */
    private JLabel istatistikKart(String baslik, Color renk) {
        JLabel lbl = new JLabel(baslik + ": —", SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(renk);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return lbl;
    }

    private void refreshUserList() {
        tableModel.setRowCount(0);
        List<String[]> users = userDAO.getAllUsers();
        for (String[] row : users) {
            tableModel.addRow(row);
        }

        // İstatistikleri güncelle
        int hasta  = userDAO.getUserCountByRole("HASTA");
        int doktor = userDAO.getUserCountByRole("DOKTOR");
        int adm    = userDAO.getUserCountByRole("ADMIN");
        hastaLabel.setText("👤 Hasta: " + hasta);
        doktorLabel.setText("👨‍⚕️ Doktor: " + doktor);
        adminLabel.setText("🛠 Admin: " + adm);
        toplamLabel.setText("📊 Toplam: " + (hasta + doktor + adm));
    }
}
