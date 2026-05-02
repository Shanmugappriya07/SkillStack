package skillstack.dao;

import skillstack.model.Certification;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Data access object for the certifications table; findByUserId returns a HashSet<Certification>. */
public class CertificationDAO implements GenericDAO<Certification> {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public int save(Certification cert) {
        String sql = "INSERT INTO certifications (user_id, title, issuer, issue_date, expiry_date, credential_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cert.getUserId());
            ps.setString(2, cert.getTitle());
            ps.setString(3, cert.getIssuer());
            ps.setString(4, cert.getIssueDate());
            ps.setString(5, cert.getExpiryDate());
            ps.setString(6, cert.getCredentialId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("CertificationDAO.save error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Certification findById(int id) {
        String sql = "SELECT * FROM certifications WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("CertificationDAO.findById error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Certification> findAll() {
        List<Certification> list = new ArrayList<>();
        String sql = "SELECT * FROM certifications";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("CertificationDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    /** Returns all certifications for a given user as a HashSet (deduplicates by credentialId). */
    public HashSet<Certification> findByUserId(int userId) {
        HashSet<Certification> set = new HashSet<>();
        String sql = "SELECT * FROM certifications WHERE user_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("CertificationDAO.findByUserId error: " + e.getMessage());
        }
        return set;
    }

    @Override
    public boolean update(Certification cert) {
        String sql = "UPDATE certifications SET title=?, issuer=?, issue_date=?, expiry_date=?, credential_id=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, cert.getTitle());
            ps.setString(2, cert.getIssuer());
            ps.setString(3, cert.getIssueDate());
            ps.setString(4, cert.getExpiryDate());
            ps.setString(5, cert.getCredentialId());
            ps.setInt(6, cert.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("CertificationDAO.update error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM certifications WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("CertificationDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    private Certification mapRow(ResultSet rs) throws SQLException {
        return new Certification(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("title"),
            rs.getString("issuer"),
            rs.getString("issue_date"),
            rs.getString("expiry_date"),
            rs.getString("credential_id")
        );
    }
}
