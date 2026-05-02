package skillstack.service;

import skillstack.dao.CertificationDAO;
import skillstack.model.Certification;

import java.util.HashSet;

/** Business logic for adding, retrieving, and removing user certifications. */
public class CertificationService {

    private final CertificationDAO certDAO = new CertificationDAO();

    /**
     * Adds a new certification for the specified user.
     * Returns the saved Certification with its generated ID, or null on failure.
     */
    public Certification addCertification(int userId, String title, String issuer,
                                          String issueDate, String expiryDate, String credentialId) {
        if (title == null || title.trim().isEmpty()) return null;
        if (issuer == null || issuer.trim().isEmpty()) return null;

        Certification cert = new Certification();
        cert.setUserId(userId);
        cert.setTitle(title.trim());
        cert.setIssuer(issuer.trim());
        cert.setIssueDate(issueDate != null ? issueDate.trim() : "");
        cert.setExpiryDate(expiryDate != null ? expiryDate.trim() : "");
        cert.setCredentialId(credentialId != null ? credentialId.trim() : "");

        int id = certDAO.save(cert);
        if (id == -1) return null;
        cert.setId(id);
        return cert;
    }

    /** Returns all certifications for a user as a HashSet. */
    public HashSet<Certification> getCertificationsForUser(int userId) {
        return certDAO.findByUserId(userId);
    }

    /** Deletes a certification by its ID; returns true on success. */
    public boolean deleteCertification(int certId) {
        return certDAO.delete(certId);
    }
}
