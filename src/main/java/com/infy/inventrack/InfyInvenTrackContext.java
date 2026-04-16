package com.infy.inventrack;

import com.infy.inventrack.dao.AuditLogDao;
import com.infy.inventrack.dao.CategoryDao;
import com.infy.inventrack.dao.ProductDao;
import com.infy.inventrack.dao.UserDao;
import com.infy.inventrack.dao.jdbc.JdbcAuditLogDao;
import com.infy.inventrack.dao.jdbc.JdbcCategoryDao;
import com.infy.inventrack.dao.jdbc.JdbcProductDao;
import com.infy.inventrack.dao.jdbc.JdbcUserDao;
import com.infy.inventrack.db.ConnectionFactory;
import com.infy.inventrack.db.DatabaseInitializer;
import com.infy.inventrack.service.AuditService;
import com.infy.inventrack.service.AuthorizationService;
import com.infy.inventrack.service.CategoryService;
import com.infy.inventrack.service.InventoryService;
import com.infy.inventrack.service.ProductService;
import com.infy.inventrack.service.UserService;

public class InfyInvenTrackContext {
    private final ConnectionFactory connectionFactory;
    private final DatabaseInitializer databaseInitializer;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final InventoryService inventoryService;
    private final UserService userService;

    public InfyInvenTrackContext(String jdbcUrl, String username, String password) {
        this.connectionFactory = new ConnectionFactory(jdbcUrl, username, password);
        this.databaseInitializer = new DatabaseInitializer(connectionFactory);

        ProductDao productDao = new JdbcProductDao(connectionFactory);
        CategoryDao categoryDao = new JdbcCategoryDao(connectionFactory);
        UserDao userDao = new JdbcUserDao(connectionFactory);
        AuditLogDao auditLogDao = new JdbcAuditLogDao(connectionFactory);

        AuthorizationService authorizationService = new AuthorizationService();
        AuditService auditService = new AuditService(auditLogDao);

        this.productService = new ProductService(productDao, categoryDao, authorizationService, auditService);
        this.categoryService = new CategoryService(categoryDao, productDao, authorizationService, auditService);
        this.inventoryService = new InventoryService(productDao, authorizationService, auditService);
        this.userService = new UserService(userDao, auditService);
    }

    public void initialize(boolean seedData) {
        databaseInitializer.initializeSchema();
        if (seedData) {
            databaseInitializer.seedData();
        }
    }

    public ProductService getProductService() {
        return productService;
    }

    public CategoryService getCategoryService() {
        return categoryService;
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public UserService getUserService() {
        return userService;
    }

    public ConnectionFactory getConnectionFactory() {
        return connectionFactory;
    }
}
