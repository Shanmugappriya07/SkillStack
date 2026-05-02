package skillstack.dao;

import skillstack.model.Skill;
import skillstack.model.Skill.ProficiencyLevel;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Data access object for the skills table; findByUserId returns a HashSet<Skill>. */
public class SkillDAO implements GenericDAO<Skill> {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public int save(Skill skill) {
        String sql = "INSERT INTO skills (user_id, name, category, proficiency_level) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, skill.getUserId());
            ps.setString(2, skill.getName());
            ps.setString(3, skill.getCategory());
            ps.setString(4, skill.getProficiencyLevel().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("SkillDAO.save error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Skill findById(int id) {
        String sql = "SELECT * FROM skills WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("SkillDAO.findById error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Skill> findAll() {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT * FROM skills";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("SkillDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    /** Returns all skills for a given user as a HashSet (deduplicates by name). */
    public HashSet<Skill> findByUserId(int userId) {
        HashSet<Skill> set = new HashSet<>();
        String sql = "SELECT * FROM skills WHERE user_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("SkillDAO.findByUserId error: " + e.getMessage());
        }
        return set;
    }

    /** Returns all skills for a user filtered by category. */
    public HashSet<Skill> findByUserIdAndCategory(int userId, String category) {
        HashSet<Skill> set = new HashSet<>();
        String sql = "SELECT * FROM skills WHERE user_id = ? AND category = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("SkillDAO.findByUserIdAndCategory error: " + e.getMessage());
        }
        return set;
    }

    @Override
    public boolean update(Skill skill) {
        String sql = "UPDATE skills SET name=?, category=?, proficiency_level=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, skill.getName());
            ps.setString(2, skill.getCategory());
            ps.setString(3, skill.getProficiencyLevel().name());
            ps.setInt(4, skill.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SkillDAO.update error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM skills WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SkillDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    private Skill mapRow(ResultSet rs) throws SQLException {
        return new Skill(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("name"),
            rs.getString("category"),
            ProficiencyLevel.valueOf(rs.getString("proficiency_level"))
        );
    }
}
