package com.infy.inventrack.service;

import com.infy.inventrack.dao.UserDao;
import com.infy.inventrack.exception.DuplicateResourceException;
import com.infy.inventrack.exception.ValidationException;
import com.infy.inventrack.model.User;

import java.util.regex.Pattern;

public class UserService {
    private static final Pattern LOWERCASE = Pattern.compile(".*[a-z].*");
    private static final Pattern UPPERCASE = Pattern.compile(".*[A-Z].*");
    private static final Pattern DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern SPECIAL = Pattern.compile(".*[^A-Za-z0-9].*");

    private final UserDao userDao;
    private final AuditService auditService;

    public UserService(UserDao userDao, AuditService auditService) {
        this.userDao = userDao;
        this.auditService = auditService;
    }

    public User registerUser(User user) {
        validateUser(user);
        if (userDao.existsByUserName(user.getUserName())) {
            throw new DuplicateResourceException("Username already exists");
        }
        User savedUser = userDao.save(user);
        auditService.log("CREATE", "USER", user.getUserName(), savedUser.getUserId(), "User registered");
        return savedUser;
    }

    public String registerUserStatus(User user) {
        return ResponseHandler.asStatus(() -> {
            User savedUser = registerUser(user);
            return "201 - User registered: " + savedUser.toString();
        });
    }

    private void validateUser(User user) {
        if (user == null) {
            throw new ValidationException("User is required");
        }
        if (user.getUserName() == null || user.getUserName().trim().length() < 3) {
            throw new ValidationException("Username must be at least 3 characters");
        }
        String password = user.getPassword();
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
        if (!LOWERCASE.matcher(password).matches()
                || !UPPERCASE.matcher(password).matches()
                || !DIGIT.matcher(password).matches()
                || !SPECIAL.matcher(password).matches()) {
            throw new ValidationException("Password must contain lowercase, uppercase, digit, and special character");
        }
        if (user.getRole() == null) {
            throw new ValidationException("User role is required");
        }
    }
}
