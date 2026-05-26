import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // 1. KULLANICI KAYIT METODU
    public boolean registerUser(String name, String email, String password, String role, String department) {
        // Önce aynı e-posta kayıtlı mı kontrol et
        if (emailMevcutMu(email)) {
            System.out.println("Bu e-posta zaten kayıtlı: " + email);
            return false;
        }

        String sql = "INSERT INTO Users (name, email, password, role, department) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.setString(4, role);

            if ("DOKTOR".equals(role)) {
                pstmt.setString(5, department);
            } else {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
            }

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Kayıt hatası: " + e.getMessage());
            return false;
        }
    }

    // E-posta mükerrerlik kontrolü
    public boolean emailMevcutMu(String email) {
        String sql = "SELECT COUNT(*) FROM Users WHERE email = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("E-posta kontrol hatası: " + e.getMessage());
        }
        return false;
    }

    // 2. KULLANICI GİRİŞ METODU
    public User loginUser(String email, String password) {
        String sql = "SELECT * FROM Users WHERE email = ? AND password = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("department")
                );
            }
        } catch (SQLException e) {
            System.out.println("Giriş hatası: " + e.getMessage());
        }
        return null;
    }

    // 3. DOKTORLARI LİSTELEME METODU
    public List<String[]> getAllDoctors() {
        List<String[]> doctorList = new ArrayList<>();
        String sql = "SELECT id, name, department FROM Users WHERE role = 'DOKTOR' ORDER BY name";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dept = rs.getString("department");
                doctorList.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        (dept != null && !dept.isEmpty()) ? dept : "Belirtilmemiş"
                });
            }
        } catch (SQLException e) {
            System.out.println("Doktor listesi hatası: " + e.getMessage());
        }
        return doctorList;
    }

    // 4. TÜM KULLANICILARI LİSTELE (Admin)
    public List<String[]> getAllUsers() {
        List<String[]> userList = new ArrayList<>();
        String sql = "SELECT id, name, email, role FROM Users ORDER BY role, name";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                userList.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role")
                });
            }
        } catch (SQLException e) {
            System.out.println("Kullanıcı listesi hatası: " + e.getMessage());
        }
        return userList;
    }

    // 5. KULLANICI SİL (Admin) — ilgili randevuları da siler (orphan önleme)
    public boolean deleteUser(int userId) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Transaction başlat

            // Önce kullanıcının randevularını sil
            String deleteApps = "DELETE FROM Appointments WHERE hasta_id = ? OR doctor_id = ?";
            PreparedStatement appStmt = conn.prepareStatement(deleteApps);
            appStmt.setInt(1, userId);
            appStmt.setInt(2, userId);
            appStmt.executeUpdate();

            // Sonra kullanıcıyı sil
            String deleteUser = "DELETE FROM Users WHERE id = ?";
            PreparedStatement userStmt = conn.prepareStatement(deleteUser);
            userStmt.setInt(1, userId);
            int etkilenen = userStmt.executeUpdate();

            conn.commit();
            conn.setAutoCommit(true);
            return etkilenen > 0;

        } catch (SQLException e) {
            System.out.println("Kullanıcı silme hatası: " + e.getMessage());
            try {
                DatabaseConnection.getInstance().getConnection().rollback();
                DatabaseConnection.getInstance().getConnection().setAutoCommit(true);
            } catch (SQLException ignored) {}
            return false;
        }
    }

    // 6. PROFİL GÜNCELLEME
    public boolean updateUserProfile(int userId, String newName, String newPassword) {
        String sql = "UPDATE Users SET name = ?, password = ? WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newName);
            pstmt.setString(2, newPassword);
            pstmt.setInt(3, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Profil güncelleme hatası: " + e.getMessage());
            return false;
        }
    }

    // 7. İSTATİSTİK: Rol bazlı kullanıcı sayısı (Admin paneli için)
    public int getUserCountByRole(String role) {
        String sql = "SELECT COUNT(*) FROM Users WHERE role = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("Sayım hatası: " + e.getMessage());
        }
        return 0;
    }
}
