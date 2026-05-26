import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton veritabanı bağlantı sınıfı.
 * Bağlantı koptuğunda otomatik olarak yeniden bağlanmayı dener.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    // MySQL 8.0+ için gerekli parametreler
    private final String url = "jdbc:mysql://localhost:3306/HastaneOtomasyonDB"
            + "?useSSL=false&serverTimezone=Turkey&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    private final String username = "root";
    private final String password = "rumeli";

    private DatabaseConnection() throws SQLException {
        baglan();
    }

    private void baglan() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(url, username, password);
            System.out.println("Veritabanı bağlantısı başarılı.");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC sürücüsü bulunamadı: " + e.getMessage());
        }
    }

    /**
     * Bağlantı kapalıysa veya null ise yeniden bağlanır.
     */
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else {
            // Bağlantı kopmuşsa yeniden kur
            try {
                if (instance.connection == null || instance.connection.isClosed()) {
                    System.out.println("Bağlantı koptu, yeniden bağlanılıyor...");
                    instance.baglan();
                }
            } catch (SQLException e) {
                System.out.println("Bağlantı kontrol hatası, yeniden deneniyor: " + e.getMessage());
                instance.baglan();
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
