package skillstack.service;

import skillstack.dao.UserDAO;
import skillstack.model.User;

/** Handles user registration and login authentication logic. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a new user if the email is not already taken.
     * Returns the saved User on success, or null on failure.
     * Sets errorMessage if registration fails.
     */
    public User register(String name, String email, String password, String careerGoal) {
        if (name == null || name.trim().isEmpty()) return null;
        if (email == null || email.trim().isEmpty() || !email.contains("@")) return null;
        if (password == null || password.length() < 4) return null;

        if (userDAO.findByEmail(email.trim()) != null) {
            return null; // email already exists
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPassword(password);
        user.setCareerGoal(careerGoal != null ? careerGoal.trim() : "");

        int generatedId = userDAO.save(user);
        if (generatedId == -1) return null;

        user.setId(generatedId);
        return user;
    }

    /**
     * Authenticates a user by email and password.
     * Returns the matching User on success, or null if credentials are wrong.
     */
    public User login(String email, String password) {
        if (email == null || password == null) return null;
        User user = userDAO.findByEmail(email.trim());
        if (user == null) return null;
        if (!user.getPassword().equals(password)) return null;
        return user;
    }
}
