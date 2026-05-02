// dao/ReservationDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Reservation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Reservation> findAll() {
        List<Reservation> liste = new ArrayList<>();
        String sql = """
            SELECT r.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre,
                   ch.prix_nuit
            FROM reservation r
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            ORDER BY r.date_arrivee DESC
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Reservation> findByStatut(String statut) {
        List<Reservation> liste = new ArrayList<>();
        String sql = """
            SELECT r.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre,
                   ch.prix_nuit
            FROM reservation r
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            WHERE r.statut = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Reservation> findByClient(int clientId) {
        List<Reservation> liste = new ArrayList<>();
        String sql = """
            SELECT r.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre,
                   ch.prix_nuit
            FROM reservation r
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            WHERE r.client_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean isChambreDisponible(int chambreId, LocalDate arrivee, LocalDate depart) {
        String sql = """
            SELECT COUNT(*) FROM reservation
            WHERE chambre_id = ?
            AND statut = 'Confirmee'
            AND date_arrivee < ?
            AND date_depart > ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chambreId);
            ps.setDate(2, Date.valueOf(depart));
            ps.setDate(3, Date.valueOf(arrivee));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public Reservation findById(int id) {
        String sql = """
            SELECT r.*,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client,
                   ch.numero AS numero_chambre,
                   ch.prix_nuit
            FROM reservation r
            JOIN client c ON r.client_id = c.id
            JOIN chambre ch ON r.chambre_id = ch.id
            WHERE r.id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Reservation r) {
        String sql = """
            INSERT INTO reservation
            (client_id, chambre_id, date_arrivee, date_depart, nb_personnes, statut)
            VALUES (?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getClientId());
            ps.setInt(2, r.getChambreId());
            ps.setDate(3, Date.valueOf(r.getDateArrivee()));
            ps.setDate(4, Date.valueOf(r.getDateDepart()));
            ps.setInt(5, r.getNbPersonnes());
            ps.setString(6, r.getStatut());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Reservation r) {
        String sql = """
            UPDATE reservation SET
            client_id=?, chambre_id=?, date_arrivee=?,
            date_depart=?, nb_personnes=?, statut=?
            WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getClientId());
            ps.setInt(2, r.getChambreId());
            ps.setDate(3, Date.valueOf(r.getDateArrivee()));
            ps.setDate(4, Date.valueOf(r.getDateDepart()));
            ps.setInt(5, r.getNbPersonnes());
            ps.setString(6, r.getStatut());
            ps.setInt(7, r.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE reservation SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reservation WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countByStatut(String statut) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE statut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Reservation mapResultSet(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setClientId(rs.getInt("client_id"));
        r.setChambreId(rs.getInt("chambre_id"));
        r.setDateArrivee(rs.getDate("date_arrivee").toLocalDate());
        r.setDateDepart(rs.getDate("date_depart").toLocalDate());
        r.setNbPersonnes(rs.getInt("nb_personnes"));
        r.setStatut(rs.getString("statut"));
        try {
            r.setNomClient(rs.getString("nom_client"));
            r.setNumeroChambre(rs.getString("numero_chambre"));
            r.setPrixNuit(rs.getDouble("prix_nuit"));
        } catch (SQLException ignored) {}
        return r;
    }
}