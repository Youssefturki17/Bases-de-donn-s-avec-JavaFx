// dao/EmployeDAO.java
package hotel.dao;

import hotel.config.DatabaseConnection;
import hotel.models.Employe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeDAO {

    private Connection conn = DatabaseConnection.getInstance();

    public List<Employe> findAll() {
        List<Employe> liste = new ArrayList<>();
        String sql = "SELECT * FROM employe ORDER BY nom";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Employe> findByPoste(String poste) {
        List<Employe> liste = new ArrayList<>();
        String sql = "SELECT * FROM employe WHERE poste = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, poste);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Employe findById(int id) {
        String sql = "SELECT * FROM employe WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Employe> search(String keyword) {
        List<Employe> liste = new ArrayList<>();
        String sql = "SELECT * FROM employe WHERE nom LIKE ? OR prenom LIKE ? OR poste LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public boolean insert(Employe e) {
        String sql = "INSERT INTO employe (nom, prenom, email, telephone, poste, salaire, statut) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getEmail());
            ps.setString(4, e.getTelephone());
            ps.setString(5, e.getPoste());
            ps.setDouble(6, e.getSalaire());
            ps.setString(7, e.getStatut());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }

    public boolean update(Employe e) {
        String sql = "UPDATE employe SET nom=?, prenom=?, email=?, telephone=?, poste=?, salaire=?, statut=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getEmail());
            ps.setString(4, e.getTelephone());
            ps.setString(5, e.getPoste());
            ps.setDouble(6, e.getSalaire());
            ps.setString(7, e.getStatut());
            ps.setInt(8, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM employe WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM employe WHERE statut = 'Actif'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Employe mapResultSet(ResultSet rs) throws SQLException {
        Employe e = new Employe();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setEmail(rs.getString("email"));
        e.setTelephone(rs.getString("telephone"));
        e.setPoste(rs.getString("poste"));
        e.setSalaire(rs.getDouble("salaire"));
        e.setStatut(rs.getString("statut"));
        return e;
    }
}