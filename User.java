public class User {
    private int id;
    private String name;
    private String email;
    private String role;
    private String department; // YENİ ALAN

    public User(int id, String name, String email, String role, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.department = department;
    }

    // Mevcut getter'ların altına bunu ekle:
    public String getDepartment() { return department; }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
}