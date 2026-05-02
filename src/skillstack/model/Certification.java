package skillstack.model;

import java.io.Serializable;
import java.util.Objects;

/** Represents a professional certification belonging to a user. */
public class Certification implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String title;
    private String issuer;
    private String issueDate;
    private String expiryDate;
    private String credentialId;

    public Certification() {}

    public Certification(int id, int userId, String title, String issuer,
                         String issueDate, String expiryDate, String credentialId) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.issuer = issuer;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.credentialId = credentialId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getCredentialId() { return credentialId; }
    public void setCredentialId(String credentialId) { this.credentialId = credentialId; }

    /** Equality based on userId + credentialId so HashSet deduplicates correctly. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Certification)) return false;
        Certification c = (Certification) o;
        return userId == c.userId && Objects.equals(credentialId, c.credentialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, credentialId);
    }

    @Override
    public String toString() {
        return title + " by " + issuer + " (" + issueDate + ")";
    }
}
