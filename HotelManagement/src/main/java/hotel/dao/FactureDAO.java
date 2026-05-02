// dao/FactureDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Facture;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Facture> findAll() {
        List<Facture> liste = new ArrayList<>();
        String sql = """
            SELECT f.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre
            FROM facture f
            JOIN reservation r ON f.reservation_id = r.id
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            ORDER BY f.date_emission DESC
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Facture> findByStatut(String statut) {
        List<Facture> liste = new ArrayList<>();
        String sql = """
            SELECT f.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre
            FROM facture f
            JOIN reservation r ON f.reservation_id = r.id
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            WHERE f.statut_paiement = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Facture findByReservation(int reservationId) {
        String sql = "SELECT * FROM facture WHERE reservation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Facture f) {
        String sql = """
            INSERT INTO facture
            (reservation_id, montant_chambre, montant_services, montant_total, statut_paiement)
            VALUES (?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, f.getReservationId());
            ps.setDouble(2, f.getMontantChambre());
            ps.setDouble(3, f.getMontantServices());
            ps.setDouble(4, f.getMontantTotal());
            ps.setString(5, f.getStatutPaiement());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE facture SET statut_paiement = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM facture WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public double getRevenuTotal() {
        String sql = "SELECT SUM(montant_total) FROM facture WHERE statut_paiement = 'Payee'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double getRevenuMois(int mois, int annee) {
        String sql = """
            SELECT SUM(montant_total) FROM facture
            WHERE statut_paiement = 'Payee'
            AND MONTH(date_emission) = ?
            AND YEAR(date_emission) = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mois);
            ps.setInt(2, annee);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Facture mapResultSet(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setId(rs.getInt("id"));
        f.setReservationId(rs.getInt("reservation_id"));
        f.setMontantChambre(rs.getDouble("montant_chambre"));
        f.setMontantServices(rs.getDouble("montant_services"));
        f.setMontantTotal(rs.getDouble("montant_total"));
        f.setStatutPaiement(rs.getString("statut_paiement"));
        if (rs.getDate("date_emission") != null)
            f.setDateEmission(rs.getDate("date_emission").toLocalDate());
        try {
            f.setNomClient(rs.getString("nom_client"));
            f.setNumeroChambre(rs.getString("numero_chambre"));
        } catch (SQLException ignored) {}
        return f;
    }
}