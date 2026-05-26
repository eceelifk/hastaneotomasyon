import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    // 1. Saat dilimi boş mu?
    public boolean isSlotAvailable(int doctorId, String date, String time) {
        String sql = "SELECT COUNT(*) FROM Appointments WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ? AND status = 'AKTIF'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, doctorId);
            pstmt.setString(2, date);
            pstmt.setString(3, time);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) {
            System.out.println("Saat kontrol hatası: " + e.getMessage());
        }
        return false;
    }

    // 2. Randevu oluştur
    public boolean createAppointment(int hastaId, int doctorId, String date, String time) {
        if (!isSlotAvailable(doctorId, date, time)) {
            System.out.println("Bu randevu saati dolu: " + date + " " + time);
            return false;
        }

        String sql = "INSERT INTO Appointments (hasta_id, doctor_id, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, 'AKTIF')";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, hastaId);
            pstmt.setInt(2, doctorId);
            pstmt.setString(3, date);
            pstmt.setString(4, time);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Randevu oluşturma hatası: " + e.getMessage());
            return false;
        }
    }

    // 3. Randevu iptal
    public boolean cancelAppointment(int appointmentId) {
        String sql = "UPDATE Appointments SET status = 'IPTAL' WHERE id = ? AND status = 'AKTIF'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, appointmentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Randevu iptal hatası: " + e.getMessage());
            return false;
        }
    }

    // 4. Doktorun aktif randevuları (tarih sıralı)
    public List<String[]> getAppointmentsForDoctor(int doctorId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT a.id, u.name, a.appointment_date, a.appointment_time " +
                "FROM Appointments a " +
                "JOIN Users u ON a.hasta_id = u.id " +
                "WHERE a.doctor_id = ? AND a.status = 'AKTIF' " +
                "ORDER BY a.appointment_date, a.appointment_time";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time")
                });
            }
        } catch (SQLException e) {
            System.out.println("Doktor randevu listeleme hatası: " + e.getMessage());
        }
        return list;
    }

    // 5. Hastanın aktif randevuları (tarih sıralı)
    public List<String[]> getAppointmentsForPatient(int hastaId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT a.id, u.name, a.appointment_date, a.appointment_time " +
                "FROM Appointments a " +
                "JOIN Users u ON a.doctor_id = u.id " +
                "WHERE a.hasta_id = ? AND a.status = 'AKTIF' " +
                "ORDER BY a.appointment_date, a.appointment_time";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, hastaId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time")
                });
            }
        } catch (SQLException e) {
            System.out.println("Hasta randevu listeleme hatası: " + e.getMessage());
        }
        return list;
    }

    // 6. Randevuyu tamamla + reçete kaydet
    public boolean completeAppointment(int appointmentId, String prescription) {
        String sql = "UPDATE Appointments SET status = 'TAMAMLANDI', prescription = ? WHERE id = ? AND status = 'AKTIF'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, prescription);
            pstmt.setInt(2, appointmentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Randevu tamamlama hatası: " + e.getMessage());
            return false;
        }
    }

    // 7. Hastanın tamamlanmış randevuları ve reçeteleri
    public List<String[]> getPrescriptionsForPatient(int hastaId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT u.name, a.appointment_date, a.prescription " +
                "FROM Appointments a " +
                "JOIN Users u ON a.doctor_id = u.id " +
                "WHERE a.hasta_id = ? AND a.status = 'TAMAMLANDI' " +
                "ORDER BY a.appointment_date DESC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, hastaId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        rs.getString("name"),
                        rs.getString("appointment_date"),
                        rs.getString("prescription") != null ? rs.getString("prescription") : "Not girilmemiş"
                });
            }
        } catch (SQLException e) {
            System.out.println("Reçete listeleme hatası: " + e.getMessage());
        }
        return list;
    }
}
