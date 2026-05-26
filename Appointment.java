public class Appointment {
    private int id;
    private int hastaId;
    private int doctorId;
    private String appointmentDate;
    private String appointmentTime;
    private String status; // 'AKTIF', 'IPTAL', 'TAMAMLANDI'

    public Appointment(int id, int hastaId, int doctorId, String appointmentDate, String appointmentTime, String status) {
        this.id = id;
        this.hastaId = hastaId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public int getHastaId() { return hastaId; }
    public int getDoctorId() { return doctorId; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public String getStatus() { return status; }
}