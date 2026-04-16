package com.infy.inventrack;

import com.infy.inventrack.model.Category;
import com.infy.inventrack.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryServiceTest extends BaseIntegrationTest {
    @Test
    void shouldCreateCategory() {
        String status = context.getCategoryService().manageCategory(new Category("Gaming"), "create", UserRole.ADMIN);

        assertEquals("201 - Category created", status);
    }

    @Test
    void shouldPreventDeleteWhenCategoryInUse() {
        String status = context.getCategoryService().manageCategory(new Category("Electronics"), "delete", UserRole.ADMIN);

        assertEquals("400 - Category is in use", status);
    }
}
