package com.infy.inventrack.service;

import com.infy.inventrack.dao.CategoryDao;
import com.infy.inventrack.dao.ProductDao;
import com.infy.inventrack.exception.DuplicateResourceException;
import com.infy.inventrack.exception.ProductNotFoundException;
import com.infy.inventrack.exception.ValidationException;
import com.infy.inventrack.model.Product;
import com.infy.inventrack.model.UserRole;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ProductService {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final AuthorizationService authorizationService;
    private final AuditService auditService;

    public ProductService(ProductDao productDao, CategoryDao categoryDao,
                          AuthorizationService authorizationService, AuditService auditService) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.authorizationService = authorizationService;
        this.auditService = auditService;
    }

    public String createProduct(Product product, int userId, UserRole role) {
        return ResponseHandler.asStatus(() -> {
            authorizationService.requireAdmin(role);
            validateProduct(product);
            if (productDao.existsBySku(product.getSku())) {
                throw new DuplicateResourceException("Conflict with existing SKU");
            }
            ensureCategoryExists(product.getCategory());
            productDao.save(product);
            auditService.log("CREATE", "PRODUCT", product.getSku(), userId, "Product created");
            return "201 - Successfully created the product";
        });
    }

    public Optional<Product> getProductBySKU(String sku, int userId) {
        Optional<Product> product = productDao.findBySku(sku);
        product.ifPresent(value -> auditService.log("READ", "PRODUCT", sku, userId, "Product retrieved"));
        return product;
    }

    public String updateProduct(Product product, int userId, UserRole role) {
        return ResponseHandler.asStatus(() -> {
            authorizationService.requireAdmin(role);
            validateProduct(product);
            ensureCategoryExists(product.getCategory());
            if (!productDao.update(product)) {
                throw new ProductNotFoundException("No product found");
            }
            auditService.log("UPDATE", "PRODUCT", product.getSku(), userId, "Product updated");
            return "200 - Update successfully completed";
        });
    }

    public String deleteProduct(String sku, int userId, UserRole role) {
        return ResponseHandler.asStatus(() -> {
            authorizationService.requireAdmin(role);
            if (!productDao.deleteBySku(sku)) {
                throw new ProductNotFoundException("No product found");
            }
            auditService.log("DELETE", "PRODUCT", sku, userId, "Product deleted");
            return "200 - Deleted the product";
        });
    }

    public List<Product> searchProducts(String name, String category, Double minPrice, Double maxPrice,
                                        int page, int size, String sortBy, UserRole role) {
        authorizationService.requireAuthenticated(role);
        Predicate<Product> filters = product -> true;
        if (name != null && !name.trim().isEmpty()) {
            String lowerName = name.toLowerCase();
            filters = filters.and(product -> product.getProductName().toLowerCase().contains(lowerName));
        }
        if (category != null && !category.trim().isEmpty()) {
            String lowerCategory = category.toLowerCase();
            filters = filters.and(product -> product.getCategory().toLowerCase().contains(lowerCategory));
        }
        if (minPrice != null) {
            filters = filters.and(product -> product.getPrice() >= minPrice);
        }
        if (maxPrice != null) {
            filters = filters.and(product -> product.getPrice() <= maxPrice);
        }
        Comparator<Product> comparator = buildComparator(sortBy);
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 5 : size;
        return productDao.findAll().stream()
                .filter(filters)
                .sorted(comparator)
                .skip((long) safePage * safeSize)
                .limit(safeSize)
                .collect(Collectors.toList());
    }

    public List<Product> findLowStockProducts(int threshold, UserRole role) {
        authorizationService.requireAdmin(role);
        return productDao.findAll().stream()
                .filter(product -> product.getStockQuantity() < threshold)
                .collect(Collectors.toList());
    }

    public List<Product> findTopNExpensiveProducts(int n, UserRole role) {
        authorizationService.requireAuthenticated(role);
        return productDao.findAll().stream()
                .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    private Comparator<Product> buildComparator(String sortBy) {
        if ("price".equalsIgnoreCase(sortBy)) {
            return Comparator.comparingDouble(Product::getPrice);
        }
        if ("name".equalsIgnoreCase(sortBy)) {
            return Comparator.comparing(Product::getProductName, String.CASE_INSENSITIVE_ORDER);
        }
        return Comparator.comparing(Product::getCategory, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Product::getProductName, String.CASE_INSENSITIVE_ORDER);
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Product is required");
        }
        if (isBlank(product.getProductName()) || isBlank(product.getSku()) || isBlank(product.getCategory())) {
            throw new ValidationException("Product name, SKU, and category are required");
        }
        if (product.getPrice() < 0 || product.getStockQuantity() < 0) {
            throw new ValidationException("Price and stock must be non-negative");
        }
    }

    private void ensureCategoryExists(String categoryName) {
        if (!categoryDao.findByName(categoryName).isPresent()) {
            throw new ValidationException("Category does not exist");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
