// dao/ParkingReservationDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.ParkingReservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingReservationDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<ParkingReservation> findAll() {
        List<ParkingReservation> liste = new ArrayList<>();
        String sql = """
            SELECT pr.*,
                   p.numero_place,
                   CONCAT(c.prenom,' ',c.nom) AS nom_client
            FROM parking_reservation pr
            JOIN parking p ON pr.parking_id = p.id
            JOIN reservation r ON pr.reservation_id = r.id
            JOIN client c ON r.client_id = c.id
            ORDER BY pr.date_debut DESC
        """;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(ParkingReservation pr) {
        String sql = """
            INSERT INTO parking_reservation
            (parking_id, reservation_id, immatriculation, date_debut, date_fin, montant)
            VALUES (?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pr.getParkingId());
            ps.setInt(2, pr.getReservationId());
            ps.setString(3, pr.getImmatriculation());
            ps.setDate(4, Date.valueOf(pr.getDateDebut()));
            ps.setDate(5, Date.valueOf(pr.getDateFin()));
            ps.setDouble(6, pr.getMontant());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM parking_reservation WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private ParkingReservation mapResultSet(ResultSet rs) throws SQLException {
        ParkingReservation pr = new ParkingReservation();
        pr.setId(rs.getInt("id"));
        pr.setParkingId(rs.getInt("parking_id"));
        pr.setReservationId(rs.getInt("reservation_id"));
        pr.setImmatriculation(rs.getString("immatriculation"));
        pr.setDateDebut(rs.getDate("date_debut").toLocalDate());
        pr.setDateFin(rs.getDate("date_fin").toLocalDate());
        pr.setMontant(rs.getDouble("montant"));
        try {
            pr.setNumeroPlace(rs.getString("numero_place"));
            pr.setNomClient(rs.getString("nom_client"));
        } catch (SQLException ignored) {}
        return pr;
    }
}