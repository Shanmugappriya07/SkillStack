package skillstack.model;

import java.io.Serializable;
import java.util.Objects;

/** Represents a technical skill belonging to a user. */
public class Skill implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum ProficiencyLevel {
        BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    }

    private int id;
    private int userId;
    private String name;
    private String category;
    private ProficiencyLevel proficiencyLevel;

    public Skill() {}

    public Skill(int id, int userId, String name, String category, ProficiencyLevel proficiencyLevel) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.category = category;
        this.proficiencyLevel = proficiencyLevel;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public ProficiencyLevel getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(ProficiencyLevel proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }

    /** Equality is based on userId + name so HashSet deduplicates correctly. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill)) return false;
        Skill skill = (Skill) o;
        return userId == skill.userId && Objects.equals(name, skill.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, name);
    }

    @Override
    public String toString() {
        return name + " [" + category + "] - " + proficiencyLevel;
    }
}
