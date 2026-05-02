// dao/ParkingDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Parking;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Parking> findAll() {
        List<Parking> liste = new ArrayList<>();
        String sql = "SELECT * FROM parking ORDER BY numero_place";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Parking> findLibres() {
        List<Parking> liste = new ArrayList<>();
        String sql = "SELECT * FROM parking WHERE statut = 'Libre'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Parking findById(int id) {
        String sql = "SELECT * FROM parking WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Parking p) {
        String sql = "INSERT INTO parking (numero_place, type_place, statut, prix_nuit) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNumeroPlace());
            ps.setString(2, p.getTypePlace());
            ps.setString(3, p.getStatut());
            ps.setDouble(4, p.getPrixNuit());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Parking p) {
        String sql = "UPDATE parking SET numero_place=?, type_place=?, statut=?, prix_nuit=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNumeroPlace());
            ps.setString(2, p.getTypePlace());
            ps.setString(3, p.getStatut());
            ps.setDouble(4, p.getPrixNuit());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE parking SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM parking WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countByStatut(String statut) {
        String sql = "SELECT COUNT(*) FROM parking WHERE statut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Parking mapResultSet(ResultSet rs) throws SQLException {
        Parking p = new Parking();
        p.setId(rs.getInt("id"));
        p.setNumeroPlace(rs.getString("numero_place"));
        p.setTypePlace(rs.getString("type_place"));
        p.setStatut(rs.getString("statut"));
        p.setPrixNuit(rs.getDouble("prix_nuit"));
        return p;
    }
}