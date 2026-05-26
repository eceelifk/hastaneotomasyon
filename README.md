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




