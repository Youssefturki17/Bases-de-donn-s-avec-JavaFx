// dao/ServiceDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Service> findAll() {
        List<Service> liste = new ArrayList<>();
        String sql = "SELECT * FROM service ORDER BY date_service DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Service> findByReservation(int reservationId) {
        List<Service> liste = new ArrayList<>();
        String sql = "SELECT * FROM service WHERE reservation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public double getTotalByReservation(int reservationId) {
        String sql = "SELECT SUM(prix) FROM service WHERE reservation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean insert(Service s) {
        String sql = "INSERT INTO service (reservation_id, type_service, description, prix) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getReservationId());
            ps.setString(2, s.getTypeService());
            ps.setString(3, s.getDescription());
            ps.setDouble(4, s.getPrix());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Service s) {
        String sql = "UPDATE service SET type_service=?, description=?, prix=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getTypeService());
            ps.setString(2, s.getDescription());
            ps.setDouble(3, s.getPrix());
            ps.setInt(4, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM service WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Service mapResultSet(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setId(rs.getInt("id"));
        s.setReservationId(rs.getInt("reservation_id"));
        s.setTypeService(rs.getString("type_service"));
        s.setDescription(rs.getString("description"));
        s.setPrix(rs.getDouble("prix"));
        return s;
    }
}