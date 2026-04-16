package com.infy.inventrack;

import com.infy.inventrack.model.User;
import com.infy.inventrack.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserServiceTest extends BaseIntegrationTest {
    @Test
    void shouldRegisterUserWithStrongPassword() {
        User user = new User("newCustomer", "Strong@123", UserRole.CUSTOMER);

        String status = context.getUserService().registerUserStatus(user);

        assertEquals(true, status.startsWith("201 - User registered: User{"));
    }

    @Test
    void shouldRejectWeakPassword() {
        User user = new User("newCustomer2", "weakpass", UserRole.CUSTOMER);

        String status = context.getUserService().registerUserStatus(user);

        assertEquals("400 - Password must contain lowercase, uppercase, digit, and special character", status);
    }
}
