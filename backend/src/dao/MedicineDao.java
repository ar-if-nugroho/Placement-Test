package dao;

import model.Medicine;
import java.sql.*;
import java.util.*;

public class MedicineDao {

    // ---- INSERT ----
     public void insert(Medicine m) throws Exception {
        String sql = "INSERT INTO medicines " +
                "(name, unit, price, stock, min_stock, expiry_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getUnit());
            ps.setBigDecimal(3, m.getPrice());
            ps.setInt(4, m.getStock());
            ps.setInt(5, m.getMin_stock());
            ps.setDate(6, Date.valueOf(m.getExpiry_date()));
            ps.setString(7, m.getStatus());

            ps.executeUpdate();
        }

     }

    // ---- Get All ----
    public List<Medicine> getAll() throws Exception {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY id DESC";

        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Medicine m = new Medicine();
                m.setId(rs.getInt("id"));
                m.setName(rs.getString("name"));
                m.setUnit(rs.getString("unit"));
                m.setPrice(rs.getBigDecimal("price"));
                m.setStock(rs.getInt("stock"));
                m.setMinStock(rs.getInt("min_stock"));
                m.setExpiryDate(rs.getString("expiry_date"));
                m.setStatus(rs.getString("status"));
                m.setCreatedAt(rs.getString("created_at"));

                list.add(m);
            }
        }
        return list;
    }

    // ----Update----
    public void update(int id, Medicine m) throws Exception {
        String sql = "UPDATE medicines SET price = ?, stock = ?, expiry_date = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, m.getPrice());
            ps.setInt(2, m.getStock());
            ps.setDate(3, Date.valueOf(m.getExpiryDate()));
            ps.setInt(4, id);

            ps.executeUpdate();
        }
    }

    // ----Low Stock----
    public List<Medicine> getLowStock() throws Exception {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE stock < min_stock";

        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Medicine m = new Medicine();
                m.setId(rs.getInt("id"));
                m.setName(rs.getString("name"));
                m.setStock(rs.getInt("stock"));
                m.setMinStock(rs.getInt("min_stock"));
                m.setExpiryDate(rs.getString("expiry_date"));
                m.setStatus(rs.getString("status"));
                list.add(m);
            }
        }
        return list;
    }

    // ----ED DEKAT----
     public List<Medicine> getNearExpiry() throws Exception {
        List<Medicine> list = new ArrayList<>();

        String sql = """
            SELECT * FROM medicines 
            WHERE expiry_date <= CURRENT_DATE + INTERVAL '30 days'
        """;

        try (Connection conn = Db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Medicine m = new Medicine();
                m.setId(rs.getInt("id"));
                m.setName(rs.getString("name"));
                m.setExpiryDate(rs.getString("expiry_date"));
                m.setStock(rs.getInt("stock"));
                list.add(m);
            }
        }

        return list;
    }

    //----Delete----
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM medicines WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }


    private static Item map(ResultSet rs) throws SQLException {
        Item it = new Item();
        it.id = rs.getInt("id");
        it.name = rs.getString("name");
        it.unit = rs.getString("unit");
        it.price = rs.getBigDecimal("price");
        it.stock = rs.getInt("stock");
        it.min_stock = rs.getInt("min_stock");
        it.expiry_date = rs.getString("expiry_date");
        it.createdAtMillis = rs.getString("created_ms");
        it.updatedAtMillis = rs.getString("updated_ms");
        return it;
    }
}
