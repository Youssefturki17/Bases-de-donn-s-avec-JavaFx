// dao/MouvementStockDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.MouvementStock;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<MouvementStock> findAll() {
        List<MouvementStock> liste = new ArrayList<>();
        String sql = """
            SELECT ms.*,
                   i.nom_produit,
                   CONCAT(e.prenom,' ',e.nom) AS nom_employe
            FROM mouvement_stock ms
            JOIN inventaire i ON ms.inventaire_id = i.id
            LEFT JOIN employe e ON ms.employe_id = e.id
            ORDER BY ms.date_mouvement DESC
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<MouvementStock> findByProduit(int inventaireId) {
        List<MouvementStock> liste = new ArrayList<>();
        String sql = """
            SELECT ms.*,
                   i.nom_produit,
                   CONCAT(e.prenom,' ',e.nom) AS nom_employe
            FROM mouvement_stock ms
            JOIN inventaire i ON ms.inventaire_id = i.id
            LEFT JOIN employe e ON ms.employe_id = e.id
            WHERE ms.inventaire_id = ?
            ORDER BY ms.date_mouvement DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inventaireId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(MouvementStock m) {
        String sql = """
            INSERT INTO mouvement_stock
            (inventaire_id, employe_id, type_mouvement, quantite, motif)
            VALUES (?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getInventaireId());
            ps.setInt(2, m.getEmployeId());
            ps.setString(3, m.getTypeMouvement());
            ps.setInt(4, m.getQuantite());
            ps.setString(5, m.getMotif());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM mouvement_stock WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private MouvementStock mapResultSet(ResultSet rs) throws SQLException {
        MouvementStock m = new MouvementStock();
        m.setId(rs.getInt("id"));
        m.setInventaireId(rs.getInt("inventaire_id"));
        m.setEmployeId(rs.getInt("employe_id"));
        m.setTypeMouvement(rs.getString("type_mouvement"));
        m.setQuantite(rs.getInt("quantite"));
        m.setMotif(rs.getString("motif"));
        try {
            m.setNomProduit(rs.getString("nom_produit"));
            m.setNomEmploye(rs.getString("nom_employe"));
        } catch (SQLException ignored) {}
        return m;
    }
}