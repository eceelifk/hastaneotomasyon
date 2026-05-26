import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PatientDashboard extends JFrame {
    private User patient;
    private JTextField docIdField, dateField, timeField;
    private JTable doctorTable, myAppointmentsTable;
    private DefaultTableModel docTableModel, appTableModel;
    private AppointmentDAO appointmentDAO = new AppointmentDAO();
    private UserDAO userDAO = new UserDAO();

    // Saat seçenekleri
    private static final String[] SAAT_SECENEKLERI = {
        "08:00:00", "08:30:00", "09:00:00", "09:30:00",
        "10:00:00", "10:30:00", "11:00:00", "11:30:00",
        "13:00:00", "13:30:00", "14:00:00", "14:30:00",
        "15:00:00", "15:30:00", "16:00:00", "16:30:00"
    };

    public PatientDashboard(User patient) {
        this.patient = patient;
        setTitle("Hasta Paneli - " + patient.getName());
        setSize(980, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ÜST PANEL
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel welcomeLabel = new JLabel("👤 Hoş geldiniz, Sayın " + patient.getName());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton prescriptionButton = new JButton("📋 Muayene Geçmişi");
        prescriptionButton.setBackground(new Color(52, 152, 219));
        prescriptionButton.setForeground(Color.WHITE);
        prescriptionButton.setFocusPainted(false);

        JButton profileButton = new JButton("⚙ Profilimi Düzenle");
        profileButton.setBackground(new Color(241, 196, 15));
        profileButton.setForeground(Color.BLACK);
        profileButton.setFocusPainted(false);

        JPanel topButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topButtonsPanel.setOpaque(false);
        topButtonsPanel.add(prescriptionButton);
        topButtonsPanel.add(profileButton);
        headerPanel.add(topButtonsPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // SOL PANEL: Randevu Formu
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("📅 Randevu Talep Formu"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 5, 5, 5);

        gc.gridx = 0; gc.gridy = 0;
        formPanel.add(new JLabel("Seçilen Doktor:"), gc);
        gc.gridx = 1;
        docIdField = new JTextField(12);
        docIdField.setEditable(false);
        docIdField.setBackground(new Color(236, 240, 241));
        docIdField.setToolTipText("Doktor seçmek için tablodan tıklayın");
        formPanel.add(docIdField, gc);

        gc.gridx = 0; gc.gridy = 1;
        formPanel.add(new JLabel("Tarih:"), gc);
        gc.gridx = 1;
        // Bugünün tarihini varsayılan olarak göster
        dateField = new JTextField(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dateField.setToolTipText("Format: YYYY-AA-GG  (örn: 2026-06-15)");
        formPanel.add(dateField, gc);

        gc.gridx = 0; gc.gridy = 2;
        formPanel.add(new JLabel("Saat:"), gc);
        gc.gridx = 1;
        JComboBox<String> saatBox = new JComboBox<>(SAAT_SECENEKLERI);
        formPanel.add(saatBox, gc);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        gc.insets = new Insets(12, 5, 4, 5);
        JButton bookButton = new JButton("✅ Randevu Al");
        bookButton.setBackground(new Color(46, 204, 113));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 12));
        bookButton.setFocusPainted(false);
        formPanel.add(bookButton, gc);

        gc.gridy = 4;
        gc.insets = new Insets(4, 5, 4, 5);
        JButton logoutButton = new JButton("🚪 Çıkış Yap");
        logoutButton.setBackground(new Color(231, 76, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        formPanel.add(logoutButton, gc);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 5));
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        // ORTA/SAĞ: Tablolar
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 10));

        // Üst Tablo: Doktorlar
        String[] docColumns = {"Doktor ID", "Doktor Adı", "Poliklinik / Bölüm"};
        docTableModel = new DefaultTableModel(docColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        doctorTable = new JTable(docTableModel);
        doctorTable.setSelectionBackground(new Color(174, 214, 241));
        doctorTable.setRowHeight(22);
        JScrollPane docScroll = new JScrollPane(doctorTable);
        docScroll.setBorder(BorderFactory.createTitledBorder("👨‍⚕️ Doktor Listesi (Tıklayarak Seçin)"));
        centerPanel.add(docScroll);

        // Alt Tablo: Randevular
        String[] appColumns = {"Randevu ID", "Doktor Adı", "Tarih", "Saat"};
        appTableModel = new DefaultTableModel(appColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        myAppointmentsTable = new JTable(appTableModel);
        myAppointmentsTable.setSelectionBackground(new Color(250, 215, 160));
        myAppointmentsTable.setRowHeight(22);

        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.setBorder(BorderFactory.createTitledBorder("📌 Aktif Randevularınız"));
        appPanel.add(new JScrollPane(myAppointmentsTable), BorderLayout.CENTER);

        JButton cancelAppButton = new JButton("❌ Seçili Randevuyu İptal Et");
        cancelAppButton.setBackground(new Color(231, 76, 60));
        cancelAppButton.setForeground(Color.WHITE);
        cancelAppButton.setFocusPainted(false);
        appPanel.add(cancelAppButton, BorderLayout.SOUTH);

        centerPanel.add(appPanel);
        add(centerPanel, BorderLayout.CENTER);

        refreshDoctorList();
        refreshPatientAppointments();

        // Doktor tablosundan ID seç
        doctorTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = doctorTable.getSelectedRow();
                if (row != -1) {
                    String id = docTableModel.getValueAt(row, 0).toString();
                    String ad = docTableModel.getValueAt(row, 1).toString();
                    docIdField.setText(id + " - " + ad);
                    docIdField.putClientProperty("doktorId", id);
                }
            }
        });

        // Randevu Al
        bookButton.addActionListener(e -> {
            String docIdStr = (String) docIdField.getClientProperty("doktorId");
            if (docIdStr == null || docIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen tablodan bir doktor seçin!", "Doktor Seçilmedi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String tarih = dateField.getText().trim();
            // Tarih formatı doğrula
            try {
                LocalDate secilen = LocalDate.parse(tarih, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                if (secilen.isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Geçmiş tarihli randevu alınamaz!", "Hatalı Tarih", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı hatalı!\nDoğru format: YYYY-AA-GG  (örn: 2026-06-15)", "Format Hatası", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int docId = Integer.parseInt(docIdStr);
            String saat = (String) saatBox.getSelectedItem();

            if (appointmentDAO.createAppointment(patient.getId(), docId, tarih, saat)) {
                JOptionPane.showMessageDialog(this, "Randevunuz başarıyla oluşturuldu!\n\nTarih: " + tarih + "\nSaat: " + saat, "Randevu Oluşturuldu", JOptionPane.INFORMATION_MESSAGE);
                docIdField.setText("");
                docIdField.putClientProperty("doktorId", null);
                doctorTable.clearSelection();
                refreshPatientAppointments();
            } else {
                JOptionPane.showMessageDialog(this, "Bu saat dolu! Lütfen farklı bir saat seçin.", "Randevu Alınamadı", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Randevu İptal
        cancelAppButton.addActionListener(e -> {
            int row = myAppointmentsTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "İptal etmek istediğiniz randevuyu seçin!", "Seçim Yapılmadı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int appId = Integer.parseInt(appTableModel.getValueAt(row, 0).toString());
            String doktorAdi = appTableModel.getValueAt(row, 1).toString();
            String tarih = appTableModel.getValueAt(row, 2).toString();

            int onay = JOptionPane.showConfirmDialog(this,
                    doktorAdi + " doktoru ile " + tarih + " tarihli randevunuzu iptal etmek istiyor musunuz?",
                    "Randevu İptali", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (onay == JOptionPane.YES_OPTION) {
                if (appointmentDAO.cancelAppointment(appId)) {
                    JOptionPane.showMessageDialog(this, "Randevunuz iptal edildi.", "İptal Edildi", JOptionPane.INFORMATION_MESSAGE);
                    refreshPatientAppointments();
                }
            }
        });

        // Muayene Geçmişi
        prescriptionButton.addActionListener(e -> {
            JDialog dialog = new JDialog(this, "📋 Muayene Geçmişi ve Reçeteler", true);
            dialog.setSize(580, 320);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));

            String[] cols = {"Doktor Adı", "Tarih", "Tanı / Reçete Notu"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable tablo = new JTable(model);
            tablo.setRowHeight(22);
            // Reçete kolonunu geniş tut
            tablo.getColumnModel().getColumn(2).setPreferredWidth(280);

            for (String[] row : appointmentDAO.getPrescriptionsForPatient(patient.getId())) {
                model.addRow(row);
            }

            if (model.getRowCount() == 0) {
                model.addRow(new String[]{"—", "—", "Henüz tamamlanmış muayeneniz bulunmamaktadır."});
            }

            JScrollPane scroll = new JScrollPane(tablo);
            scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
            dialog.add(scroll, BorderLayout.CENTER);

            JButton kapat = new JButton("Kapat");
            kapat.addActionListener(ev -> dialog.dispose());
            JPanel bp = new JPanel(new FlowLayout(FlowLayout.CENTER));
            bp.add(kapat);
            dialog.add(bp, BorderLayout.SOUTH);
            dialog.setVisible(true);
        });

        // Profil Düzenle
        profileButton.addActionListener(e -> {
            JDialog profileDialog = new JDialog(this, "⚙ Profilimi Düzenle", true);
            profileDialog.setSize(320, 220);
            profileDialog.setLocationRelativeTo(this);
            profileDialog.setLayout(new GridBagLayout());
            GridBagConstraints pgc = new GridBagConstraints();
            pgc.fill = GridBagConstraints.HORIZONTAL;
            pgc.insets = new Insets(7, 10, 7, 10);

            JTextField nameInput = new JTextField(patient.getName(), 16);
            JPasswordField passInput = new JPasswordField(16);

            pgc.gridx = 0; pgc.gridy = 0;
            profileDialog.add(new JLabel("Yeni Ad Soyad:"), pgc);
            pgc.gridx = 1;
            profileDialog.add(nameInput, pgc);
            pgc.gridx = 0; pgc.gridy = 1;
            profileDialog.add(new JLabel("Yeni Şifre:"), pgc);
            pgc.gridx = 1;
            profileDialog.add(passInput, pgc);

            pgc.gridx = 0; pgc.gridy = 2; pgc.gridwidth = 2;
            pgc.insets = new Insets(14, 10, 5, 10);
            JButton kaydetBtn = new JButton("💾 Kaydet");
            kaydetBtn.setBackground(new Color(46, 204, 113));
            kaydetBtn.setForeground(Color.WHITE);
            kaydetBtn.setFocusPainted(false);
            profileDialog.add(kaydetBtn, pgc);

            kaydetBtn.addActionListener(ev -> {
                String yeniAd = nameInput.getText().trim();
                String yeniSifre = new String(passInput.getPassword());
                if (yeniAd.isEmpty() || yeniSifre.isEmpty()) {
                    JOptionPane.showMessageDialog(profileDialog, "Alanları boş bırakmayın!", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.updateUserProfile(patient.getId(), yeniAd, yeniSifre)) {
                    JOptionPane.showMessageDialog(profileDialog, "Profiliniz güncellendi. Lütfen yeniden giriş yapın.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                    profileDialog.dispose();
                    dispose();
                    new LoginRegisterUI().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(profileDialog, "Güncelleme başarısız!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            });

            profileDialog.setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginRegisterUI().setVisible(true);
        });
    }

    private void refreshDoctorList() {
        docTableModel.setRowCount(0);
        for (String[] row : userDAO.getAllDoctors()) {
            docTableModel.addRow(row);
        }
    }

    private void refreshPatientAppointments() {
        appTableModel.setRowCount(0);
        for (String[] row : appointmentDAO.getAppointmentsForPatient(patient.getId())) {
            appTableModel.addRow(row);
        }
    }
}
