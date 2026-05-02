package skillstack.service;

import skillstack.dao.SkillDAO;
import skillstack.model.Skill;
import skillstack.model.Skill.ProficiencyLevel;

import java.util.HashSet;

/** Business logic for adding, retrieving, and filtering user skills. */
public class SkillService {

    private final SkillDAO skillDAO = new SkillDAO();

    /**
     * Adds a new skill for the specified user.
     * Returns the saved Skill with its generated ID, or null on failure.
     */
    public Skill addSkill(int userId, String name, String category, ProficiencyLevel level) {
        if (name == null || name.trim().isEmpty()) return null;
        if (category == null || category.trim().isEmpty()) return null;
        if (level == null) return null;

        Skill skill = new Skill();
        skill.setUserId(userId);
        skill.setName(name.trim());
        skill.setCategory(category.trim());
        skill.setProficiencyLevel(level);

        int id = skillDAO.save(skill);
        if (id == -1) return null;
        skill.setId(id);
        return skill;
    }

    /** Returns all skills for a user as a HashSet. */
    public HashSet<Skill> getSkillsForUser(int userId) {
        return skillDAO.findByUserId(userId);
    }

    /** Returns skills for a user filtered by category. */
    public HashSet<Skill> filterByCategory(int userId, String category) {
        return skillDAO.findByUserIdAndCategory(userId, category);
    }

    /** Deletes a skill by its ID; returns true on success. */
    public boolean deleteSkill(int skillId) {
        return skillDAO.delete(skillId);
    }
}
