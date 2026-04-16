package com.infy.inventrack.service;

import com.infy.inventrack.dao.ProductDao;
import com.infy.inventrack.exception.ProductNotFoundException;
import com.infy.inventrack.exception.ValidationException;
import com.infy.inventrack.model.Product;
import com.infy.inventrack.model.UserRole;

public class InventoryService {
    private final ProductDao productDao;
    private final AuthorizationService authorizationService;
    private final AuditService auditService;

    public InventoryService(ProductDao productDao, AuthorizationService authorizationService, AuditService auditService) {
        this.productDao = productDao;
        this.authorizationService = authorizationService;
        this.auditService = auditService;
    }

    public int getStockBySKU(String sku, UserRole role) {
        authorizationService.requireAuthenticated(role);
        return productDao.findBySku(sku)
                .map(Product::getStockQuantity)
                .orElseThrow(() -> new ProductNotFoundException("No product found"));
    }

    public synchronized String reserveStock(String sku, int quantity, int userId, UserRole role) {
        return ResponseHandler.asStatus(() -> {
            authorizationService.requireAuthenticated(role);
            if (quantity <= 0) {
                throw new ValidationException("Quantity must be greater than zero");
            }
            Product product = productDao.findBySku(sku)
                    .orElseThrow(() -> new ProductNotFoundException("No product found"));
            if (product.getStockQuantity() < quantity) {
                return "409 - insufficient stock";
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);
            productDao.update(product);
            auditService.log("RESERVE", "PRODUCT", sku, userId, "Reserved quantity " + quantity);
            return "200 - stock with [" + quantity + "] is reserved";
        });
    }

    public double calculateTotalInventoryValue(UserRole role) {
        authorizationService.requireAdmin(role);
        return productDao.findAll().stream()
                .mapToDouble(product -> product.getPrice() * product.getStockQuantity())
                .sum();
    }
}
