package com.infy.inventrack.service;

import com.infy.inventrack.exception.UnauthorizedException;
import com.infy.inventrack.model.UserRole;

public class AuthorizationService {
    public void requireAdmin(UserRole role) {
        if (role != UserRole.ADMIN) {
            throw new UnauthorizedException("403 - Admin access required");
        }
    }

    public void requireAuthenticated(UserRole role) {
        if (role == null) {
            throw new UnauthorizedException("403 - Role is required");
        }
    }
}
