package com.infy.inventrack;

import com.infy.inventrack.model.Product;
import com.infy.inventrack.model.UserRole;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest extends BaseIntegrationTest {
    @Test
    void shouldCreateProductForAdmin() {
        Product product = new Product(0, "Laptop Sleeve", "SKU-2000", 1299.00, "sleeve.jpg",
                "Accessories", "Water-resistant sleeve", "CarryNest", 20);

        String status = context.getProductService().createProduct(product, 1, UserRole.ADMIN);

        assertEquals("201 - Successfully created the product", status);
        assertTrue(context.getProductService().getProductBySKU("SKU-2000", 1).isPresent());
    }

    @Test
    void shouldRejectDuplicateSku() {
        Product duplicate = new Product(0, "Another Keyboard", "SKU-1001", 5599.00, "keyboard2.jpg",
                "Electronics", "Duplicate sku test", "KeyPro", 6);

        String status = context.getProductService().createProduct(duplicate, 1, UserRole.ADMIN);

        assertEquals("409 - Conflict with existing SKU", status);
    }

    @Test
    void shouldReturnOptionalForRetrieval() {
        Optional<Product> product = context.getProductService().getProductBySKU("SKU-1001", 1);

        assertTrue(product.isPresent());
        assertEquals("Mechanical Keyboard", product.get().getProductName());
    }

    @Test
    void shouldSearchAndSortProducts() {
        List<Product> products = context.getProductService()
                .searchProducts("", "", 1000.0, 5000.0, 0, 5, "price", UserRole.CUSTOMER);

        assertFalse(products.isEmpty());
        assertTrue(products.get(0).getPrice() <= products.get(products.size() - 1).getPrice());
    }
}
