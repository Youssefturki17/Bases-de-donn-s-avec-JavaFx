// dao/ChambreDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Chambre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChambreDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Chambre> findAll() {
        List<Chambre> liste = new ArrayList<>();
        String sql = "SELECT * FROM chambre ORDER BY numero";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Chambre> findDisponibles() {
        List<Chambre> liste = new ArrayList<>();
        String sql = "SELECT * FROM chambre WHERE statut = 'Disponible'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Chambre findById(int id) {
        String sql = "SELECT * FROM chambre WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Chambre c) {
        String sql = "INSERT INTO chambre (numero, type, prix_nuit, capacite, statut, description) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setString(2, c.getType());
            ps.setDouble(3, c.getPrixNuit());
            ps.setInt(4, c.getCapacite());
            ps.setString(5, c.getStatut());
            ps.setString(6, c.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Chambre c) {
        String sql = "UPDATE chambre SET numero=?, type=?, prix_nuit=?, capacite=?, statut=?, description=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNumero());
            ps.setString(2, c.getType());
            ps.setDouble(3, c.getPrixNuit());
            ps.setInt(4, c.getCapacite());
            ps.setString(5, c.getStatut());
            ps.setString(6, c.getDescription());
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM chambre WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countByStatut(String statut) {
        String sql = "SELECT COUNT(*) FROM chambre WHERE statut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Chambre mapResultSet(ResultSet rs) throws SQLException {
        Chambre c = new Chambre();
        c.setId(rs.getInt("id"));
        c.setNumero(rs.getString("numero"));
        c.setType(rs.getString("type"));
        c.setPrixNuit(rs.getDouble("prix_nuit"));
        c.setCapacite(rs.getInt("capacite"));
        c.setStatut(rs.getString("statut"));
        c.setDescription(rs.getString("description"));
        return c;
    }
}