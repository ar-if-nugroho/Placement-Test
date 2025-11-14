package model;

public class Patient {
    private int id;
    private String full_name;
    private String phone;
    private String address;
    private String createdAtMillis;
    private String updatedAtMillis;

    // Constructor kosong
    public Patient() {
    }

    // Constructor lengkap
    public Patient(int id, String full_name, String phone, String address,
                   String createdAtMillis, String updatedAtMillis) {

        this.id = id;
        this.full_name = full_name;
        this.phone = phone;
        this.address = address;
        this.createdAtMillis = createdAtMillis;
        this.updatedAtMillis = updatedAtMillis;
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getFull_name() {
        return full_name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getCreatedAtMillis() {
        return createdAtMillis;
    }

    public String getUpdatedAtMillis() {
        return updatedAtMillis;
    }

    // Setter
    public void setId(int id) {
        this.id = id;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCreatedAtMillis(String createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }

    public void setUpdatedAtMillis(String updatedAtMillis) {
        this.updatedAtMillis = updatedAtMillis;
    }
}