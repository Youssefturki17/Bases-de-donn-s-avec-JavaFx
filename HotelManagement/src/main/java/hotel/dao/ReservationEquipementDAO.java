// dao/ReservationEquipementDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.ReservationEquipement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationEquipementDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<ReservationEquipement> findAll() {
        List<ReservationEquipement> liste = new ArrayList<>();
        String sql = """
            SELECT re.*,
                   eq.nom AS nom_equipement,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client
            FROM reservation_equipement re
            JOIN equipement eq ON re.equipement_id = eq.id
            JOIN client c ON re.client_id = c.id
            ORDER BY re.date_utilisation DESC
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<ReservationEquipement> findByClient(int clientId) {
        List<ReservationEquipement> liste = new ArrayList<>();
        String sql = """
            SELECT re.*,
                   eq.nom AS nom_equipement,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client
            FROM reservation_equipement re
            JOIN equipement eq ON re.equipement_id = eq.id
            JOIN client c ON re.client_id = c.id
            WHERE re.client_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(ReservationEquipement re) {
        String sql = """
            INSERT INTO reservation_equipement
            (equipement_id, client_id, reservation_id, date_utilisation,
             heure_debut, heure_fin, nb_personnes, montant, statut)
            VALUES (?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, re.getEquipementId());
            ps.setInt(2, re.getClientId());
            ps.setInt(3, re.getReservationId());
            ps.setDate(4, Date.valueOf(re.getDateUtilisation()));
            ps.setString(5, re.getHeureDebut().toString());
            ps.setString(6, re.getHeureFin().toString());
            ps.setInt(7, re.getNbPersonnes());
            ps.setDouble(8, re.getMontant());
            ps.setString(9, re.getStatut());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE reservation_equipement SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reservation_equipement WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private ReservationEquipement mapResultSet(ResultSet rs) throws SQLException {
        ReservationEquipement re = new ReservationEquipement();
        re.setId(rs.getInt("id"));
        re.setEquipementId(rs.getInt("equipement_id"));
        re.setClientId(rs.getInt("client_id"));
        re.setReservationId(rs.getInt("reservation_id"));
        re.setDateUtilisation(rs.getDate("date_utilisation").toLocalDate());
        re.setHeureDebut(rs.getTime("heure_debut").toLocalTime());
        re.setHeureFin(rs.getTime("heure_fin").toLocalTime());
        re.setNbPersonnes(rs.getInt("nb_personnes"));
        re.setMontant(rs.getDouble("montant"));
        re.setStatut(rs.getString("statut"));
        try {
            re.setNomEquipement(rs.getString("nom_equipement"));
            re.setNomClient(rs.getString("nom_client"));
        } catch (SQLException ignored) {}
        return re;
    }
}