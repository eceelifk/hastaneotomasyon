# 🏥 Hastane Otomasyon Sistemi

Java Swing + MySQL tabanlı hastane randevu yönetim uygulaması.

## Kurulum

### 1. Veritabanı Kurulumu
```bash
mysql -u root -p < veritabani_kurulum.sql
```

### 2. Veritabanı Şifresi
`DatabaseConnection.java` dosyasında MySQL şifrenizi güncelleyin:
```java
private final String password = "rumeli"; // ← buraya kendi şifrenizi yazın
```

### 3. Çalıştırma
```bash
mvn compile exec:java -Dexec.mainClass="LoginRegisterUI"
```
veya IDE'nizden `LoginRegisterUI.java` içindeki `main` metodunu çalıştırın.

## Test Kullanıcıları
| E-posta                | Şifre      | Rol    |
|------------------------|------------|--------|
| admin@hastane.com      | admin123   | Admin  |
| ahmet@hastane.com      | doktor123  | Doktor |
| ayse@hastane.com       | doktor123  | Doktor |
| hasta@hastane.com      | hasta123   | Hasta  |

## Yapılan Düzeltmeler ve Yeni Özellikler

### 🐛 Düzeltilen Hatalar
- **DatabaseConnection**: Bağlantı koptuğunda otomatik yeniden bağlanma eklendi
- **LoginRegisterUI**: GridLayout hizalama sorunu düzeltildi, GridBagLayout ile yeniden yazıldı
- **UserDAO.deleteUser**: Kullanıcı silinirken orphan randevular da silinir (cascade transaction)
- **AppointmentDAO**: `cancelAppointment` ve `completeAppointment` sadece AKTIF randevularda çalışır
- **PatientDashboard**: Saat alanına serbest metin yerine sabit saat listesi (JComboBox) geldi
- **PatientDashboard**: Geçmiş tarihe randevu alınmasını engelleme eklendi
- **PatientDashboard**: Tarih format doğrulama eklendi

### ✨ Yeni Özellikler
- **Şifreyi Göster/Gizle**: Giriş ve kayıt ekranlarında checkbox ile şifre görünürlüğü
- **Saat Seçici Dropdown**: 08:00–16:30 arası hazır saat slotları (hatalı format girişi engellendi)
- **Mükerrer E-posta Kontrolü**: Kayıt sırasında anlamlı hata mesajı gösterilir
- **Admin İstatistik Paneli**: Hasta / Doktor / Admin ve toplam kullanıcı sayısı
- **Bugünün Randevusu Vurgusu**: Doktor panelinde bugünkü randevular sarı ile işaretlenir
- **Çok Satırlı Reçete Girişi**: Doktor muayene notunu büyük bir metin alanına girebilir
- **Enter Tuşu ile Giriş**: Şifre alanında Enter'a basınca giriş yapılır
- **Kayıt Sonrası Sekme Geçişi**: Kayıt başarılıysa Giriş Yap sekmesine otomatik geçiş
- **7 Poliklinik Seçeneği**: Ortopedi ve Dermatoloji eklendi
- **Randevu Listesi Tarih Sıralaması**: Randevular tarih/saat sırasına göre sıralı gösterilir
