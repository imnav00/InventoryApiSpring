package com.infy.inventrack.service;

import com.infy.inventrack.dao.CategoryDao;
import com.infy.inventrack.dao.ProductDao;
import com.infy.inventrack.exception.DuplicateResourceException;
import com.infy.inventrack.exception.ValidationException;
import com.infy.inventrack.model.Category;
import com.infy.inventrack.model.UserRole;

public class CategoryService {
    private final CategoryDao categoryDao;
    private final ProductDao productDao;
    private final AuthorizationService authorizationService;
    private final AuditService auditService;

    public CategoryService(CategoryDao categoryDao, ProductDao productDao,
                           AuthorizationService authorizationService, AuditService auditService) {
        this.categoryDao = categoryDao;
        this.productDao = productDao;
        this.authorizationService = authorizationService;
        this.auditService = auditService;
    }

    public String manageCategory(Category category, String action, UserRole role) {
        return ResponseHandler.asStatus(() -> {
            authorizationService.requireAdmin(role);
            validateCategory(category, action);
            if ("create".equalsIgnoreCase(action)) {
                if (categoryDao.findByName(category.getName()).isPresent()) {
                    throw new DuplicateResourceException("Category already exists");
                }
                categoryDao.save(category);
                auditService.log("CREATE", "CATEGORY", category.getName(), 0, "Category created");
                return "201 - Category created";
            }
            if ("update".equalsIgnoreCase(action)) {
                if (category.getId() <= 0) {
                    throw new ValidationException("Category id is required for update");
                }
                if (!categoryDao.update(category)) {
                    throw new ValidationException("Category does not exist");
                }
                auditService.log("UPDATE", "CATEGORY", String.valueOf(category.getId()), 0, "Category updated");
                return "200 - Category updated";
            }
            if ("delete".equalsIgnoreCase(action)) {
                boolean inUse = productDao.findAll().stream()
                        .anyMatch(product -> product.getCategory().equalsIgnoreCase(category.getName()));
                if (inUse) {
                    throw new ValidationException("Category is in use");
                }
                if (!categoryDao.deleteByName(category.getName())) {
                    throw new ValidationException("Category does not exist");
                }
                auditService.log("DELETE", "CATEGORY", category.getName(), 0, "Category deleted");
                return "200 - Category deleted";
            }
            throw new ValidationException("Unsupported category action");
        });
    }

    private void validateCategory(Category category, String action) {
        if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
            throw new ValidationException("Category name is required");
        }
        if (action == null || action.trim().isEmpty()) {
            throw new ValidationException("Action is required");
        }
    }
}
