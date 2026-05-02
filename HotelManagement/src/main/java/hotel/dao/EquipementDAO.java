// dao/EquipementDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Equipement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipementDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Equipement> findAll() {
        List<Equipement> liste = new ArrayList<>();
        String sql = "SELECT * FROM equipement ORDER BY type";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Equipement> findDisponibles() {
        List<Equipement> liste = new ArrayList<>();
        String sql = "SELECT * FROM equipement WHERE statut = 'Disponible'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Equipement findById(int id) {
        String sql = "SELECT * FROM equipement WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Equipement e) {
        String sql = """
            INSERT INTO equipement
            (nom, type, capacite_max, prix_utilisation, horaire_ouverture, horaire_fermeture, statut)
            VALUES (?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getType());
            ps.setInt(3, e.getCapaciteMax());
            ps.setDouble(4, e.getPrixUtilisation());
            ps.setString(5, e.getHoraireOuverture().toString());
            ps.setString(6, e.getHoraireFermeture().toString());
            ps.setString(7, e.getStatut());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }

    public boolean update(Equipement e) {
        String sql = """
            UPDATE equipement SET
            nom=?, type=?, capacite_max=?, prix_utilisation=?,
            horaire_ouverture=?, horaire_fermeture=?, statut=?
            WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getType());
            ps.setInt(3, e.getCapaciteMax());
            ps.setDouble(4, e.getPrixUtilisation());
            ps.setString(5, e.getHoraireOuverture().toString());
            ps.setString(6, e.getHoraireFermeture().toString());
            ps.setString(7, e.getStatut());
            ps.setInt(8, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE equipement SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM equipement WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Equipement mapResultSet(ResultSet rs) throws SQLException {
        Equipement e = new Equipement();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setType(rs.getString("type"));
        e.setCapaciteMax(rs.getInt("capacite_max"));
        e.setPrixUtilisation(rs.getDouble("prix_utilisation"));
        e.setStatut(rs.getString("statut"));
        if (rs.getTime("horaire_ouverture") != null)
            e.setHoraireOuverture(rs.getTime("horaire_ouverture").toLocalTime());
        if (rs.getTime("horaire_fermeture") != null)
            e.setHoraireFermeture(rs.getTime("horaire_fermeture").toLocalTime());
        return e;
    }
}