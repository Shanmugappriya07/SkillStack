package skillstack.model;

import java.io.Serializable;
import java.util.HashSet;

/** Represents a registered user with their skills and certifications. */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String password;
    private String careerGoal;
    private HashSet<Skill> skills;
    private HashSet<Certification> certifications;

    public User() {
        this.skills = new HashSet<>();
        this.certifications = new HashSet<>();
    }

    public User(int id, String name, String email, String password, String careerGoal) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.careerGoal = careerGoal;
        this.skills = new HashSet<>();
        this.certifications = new HashSet<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCareerGoal() { return careerGoal; }
    public void setCareerGoal(String careerGoal) { this.careerGoal = careerGoal; }

    public HashSet<Skill> getSkills() { return skills; }
    public void setSkills(HashSet<Skill> skills) { this.skills = skills; }

    public HashSet<Certification> getCertifications() { return certifications; }
    public void setCertifications(HashSet<Certification> certifications) { this.certifications = certifications; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email + "'}";
    }
}
