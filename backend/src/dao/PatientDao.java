package dao;

import model.Patient;
import java.sql.*;
import java.util.*;

public class PatientDao {

    // ------------------ INSERT ------------------
    public void insert(Patient p) throws Exception {
        String sql = "INSERT INTO Patient (full_name, phone, address) VALUES (?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getFullName());
            ps.setString(2, p.getPhone());
            ps.setString(3, p.getAddress());

            ps.executeUpdate();
        }
    }

    // ------------------ GET ALL ------------------
    public List<Patient> getAll() throws Exception {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM Patient ORDER BY id DESC";

        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Patient p = new Patient();
                p.setId(rs.getInt("id"));
                p.setFullName(rs.getString("full_name"));
                p.setPhone(rs.getString("phone"));
                p.setAddress(rs.getString("address"));
                p.setCreatedAt(rs.getString("created_at"));

                list.add(p);
            }
        }
        return list;
    }

    // ------------------ GET BY ID ------------------
    public Patient getById(int id) throws Exception {
        String sql = "SELECT * FROM Patient WHERE id = ?";
        Patient p = null;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                p = new Patient();
                p.setId(rs.getInt("id"));
                p.setFullName(rs.getString("full_name"));
                p.setPhone(rs.getString("phone"));
                p.setAddress(rs.getString("address"));
                p.setCreatedAt(rs.getString("created_at"));
            }
        }
        return p;
    }

    // ------------------ UPDATE ------------------
    public void update(int id, Patient p) throws Exception {
        String sql = "UPDATE Patient SET full_name = ?, phone = ?, address = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getFullName());
            ps.setString(2, p.getPhone());
            ps.setString(3, p.getAddress());
            ps.setInt(4, id);

            ps.executeUpdate();
        }
    }

    // ------------------ DELETE ------------------
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM Patient WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}