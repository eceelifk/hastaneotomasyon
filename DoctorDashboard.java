import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DoctorDashboard extends JFrame {
    private User doctor;
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private AppointmentDAO appointmentDAO = new AppointmentDAO();

    public DoctorDashboard(User doctor) {
        this.doctor = doctor;
        setTitle("Doktor Paneli - Dr. " + doctor.getName());
        setSize(680, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ÜST PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(31, 97, 141));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel bilgiPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        bilgiPanel.setOpaque(false);

        JLabel adLabel = new JLabel("👨‍⚕️ Dr. " + doctor.getName());
        adLabel.setForeground(Color.WHITE);
        adLabel.setFont(new Font("Arial", Font.BOLD, 16));

        String bolum = doctor.getDepartment() != null ? doctor.getDepartment() : "Belirtilmemiş";
        JLabel bolumLabel = new JLabel("🏥 Poliklinik: " + bolum);
        bolumLabel.setForeground(new Color(174, 214, 241));
        bolumLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        bilgiPanel.add(adLabel);
        bilgiPanel.add(bolumLabel);
        topPanel.add(bilgiPanel, BorderLayout.WEST);

        // Bugünün tarihi sağ üstte
        String bugun = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy",
                new java.util.Locale("tr", "TR")));
        JLabel tarihLabel = new JLabel("📅 " + bugun);
        tarihLabel.setForeground(new Color(200, 230, 255));
        tarihLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        topPanel.add(tarihLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // TABLO
        String[] columnNames = {"Randevu ID", "Hasta Adı", "Tarih", "Saat"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        appointmentTable = new JTable(tableModel);
        appointmentTable.setRowHeight(24);
        appointmentTable.setSelectionBackground(new Color(174, 214, 241));

        // Bugünün randevularını sarı ile vurgula
        String bugunSql = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        appointmentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    Object tarihObj = tableModel.getValueAt(row, 2);
                    if (tarihObj != null && tarihObj.toString().equals(bugunSql)) {
                        c.setBackground(new Color(255, 253, 200)); // Bugünün randevusu: sarı
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(appointmentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 Aktif Randevularınız  (🟡 = Bugün)"));
        add(scrollPane, BorderLayout.CENTER);

        // ALT PANEL: Butonlar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton completeButton = new JButton("✅ Muayeneyi Tamamla");
        JButton refreshButton = new JButton("🔄 Yenile");
        JButton logoutButton = new JButton("🚪 Çıkış Yap");

        completeButton.setBackground(new Color(46, 204, 113));
        completeButton.setForeground(Color.WHITE);
        completeButton.setFocusPainted(false);
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        logoutButton.setFocusPainted(false);

        bottomPanel.add(completeButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshAppointmentList();

        // Muayene Tamamla
        completeButton.addActionListener(e -> {
            int row = appointmentTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Tamamlanan hastayı tablodan seçin!", "Seçim Yapılmadı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int appId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            String hastaAdi = tableModel.getValueAt(row, 1).toString();

            // Çok satırlı not girişi
            JTextArea notAlani = new JTextArea(6, 30);
            notAlani.setLineWrap(true);
            notAlani.setWrapStyleWord(true);
            JScrollPane notScroll = new JScrollPane(notAlani);

            int secim = JOptionPane.showConfirmDialog(
                    this,
                    new Object[]{hastaAdi + " için tanı / reçete / muayene notu:", notScroll},
                    "Muayene Sonucu Gir",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (secim == JOptionPane.OK_OPTION) {
                String not = notAlani.getText().trim();
                if (not.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Muayene notu boş bırakılamaz!", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (appointmentDAO.completeAppointment(appId, not)) {
                    JOptionPane.showMessageDialog(this, "Muayene tamamlandı ve reçete sisteme kaydedildi.", "Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
                    refreshAppointmentList();
                }
            }
        });

        refreshButton.addActionListener(e -> refreshAppointmentList());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginRegisterUI().setVisible(true);
        });
    }

    private void refreshAppointmentList() {
        tableModel.setRowCount(0);
        for (String[] row : appointmentDAO.getAppointmentsForDoctor(doctor.getId())) {
            tableModel.addRow(row);
        }
        appointmentTable.repaint();
    }
}
