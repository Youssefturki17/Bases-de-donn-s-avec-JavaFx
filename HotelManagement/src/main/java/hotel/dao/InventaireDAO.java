// dao/InventaireDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Inventaire;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventaireDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Inventaire> findAll() {
        List<Inventaire> liste = new ArrayList<>();
        String sql = """
            SELECT i.*, c.nom AS categorie_nom
            FROM inventaire i
            JOIN categorie_inventaire c ON i.categorie_id = c.id
            ORDER BY c.nom, i.nom_produit
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Inventaire> findStockBas() {
        List<Inventaire> liste = new ArrayList<>();
        String sql = """
            SELECT i.*, c.nom AS categorie_nom
            FROM inventaire i
            JOIN categorie_inventaire c ON i.categorie_id = c.id
            WHERE i.quantite_stock <= i.quantite_minimum
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Inventaire findById(int id) {
        String sql = """
            SELECT i.*, c.nom AS categorie_nom
            FROM inventaire i
            JOIN categorie_inventaire c ON i.categorie_id = c.id
            WHERE i.id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Inventaire> findByCategorie(int categorieId) {
        List<Inventaire> liste = new ArrayList<>();
        String sql = """
            SELECT i.*, c.nom AS categorie_nom
            FROM inventaire i
            JOIN categorie_inventaire c ON i.categorie_id = c.id
            WHERE i.categorie_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(Inventaire i) {
        String sql = """
            INSERT INTO inventaire
            (categorie_id, nom_produit, quantite_stock, quantite_minimum, unite, prix_unitaire, fournisseur)
            VALUES (?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, i.getCategorieId());
            ps.setString(2, i.getNomProduit());
            ps.setInt(3, i.getQuantiteStock());
            ps.setInt(4, i.getQuantiteMinimum());
            ps.setString(5, i.getUnite());
            ps.setDouble(6, i.getPrixUnitaire());
            ps.setString(7, i.getFournisseur());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Inventaire i) {
        String sql = """
            UPDATE inventaire SET
            categorie_id=?, nom_produit=?, quantite_stock=?,
            quantite_minimum=?, unite=?, prix_unitaire=?, fournisseur=?
            WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, i.getCategorieId());
            ps.setString(2, i.getNomProduit());
            ps.setInt(3, i.getQuantiteStock());
            ps.setInt(4, i.getQuantiteMinimum());
            ps.setString(5, i.getUnite());
            ps.setDouble(6, i.getPrixUnitaire());
            ps.setString(7, i.getFournisseur());
            ps.setInt(8, i.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStock(int id, int quantite) {
        String sql = "UPDATE inventaire SET quantite_stock = quantite_stock + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM inventaire WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Inventaire mapResultSet(ResultSet rs) throws SQLException {
        Inventaire i = new Inventaire();
        i.setId(rs.getInt("id"));
        i.setCategorieId(rs.getInt("categorie_id"));
        i.setNomProduit(rs.getString("nom_produit"));
        i.setQuantiteStock(rs.getInt("quantite_stock"));
        i.setQuantiteMinimum(rs.getInt("quantite_minimum"));
        i.setUnite(rs.getString("unite"));
        i.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        i.setFournisseur(rs.getString("fournisseur"));
        try { i.setCategorieNom(rs.getString("categorie_nom")); }
        catch (SQLException ignored) {}
        return i;
    }
}