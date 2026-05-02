// dao/CategorieInventaireDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.CategorieInventaire;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieInventaireDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<CategorieInventaire> findAll() {
        List<CategorieInventaire> liste = new ArrayList<>();
        String sql = "SELECT * FROM categorie_inventaire ORDER BY nom";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(CategorieInventaire c) {
        String sql = "INSERT INTO categorie_inventaire (nom) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(CategorieInventaire c) {
        String sql = "UPDATE categorie_inventaire SET nom = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setInt(2, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM categorie_inventaire WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private CategorieInventaire mapResultSet(ResultSet rs) throws SQLException {
        return new CategorieInventaire(rs.getInt("id"), rs.getString("nom"));
    }
}