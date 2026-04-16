package com.infy.inventrack;

import com.infy.inventrack.model.Category;
import com.infy.inventrack.model.Product;
import com.infy.inventrack.model.User;
import com.infy.inventrack.model.UserRole;

import java.util.List;

public class InfyInvenTrackApplication {
    private static final String MYSQL_URL =
            "jdbc:mysql://localhost:3306/Inventory?createDatabaseIfNotExist=true"
                    + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "password";

    public static void main(String[] args) {
        InfyInvenTrackContext context = new InfyInvenTrackContext(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
        context.initialize(true);

        ProductServiceRunner runner = new ProductServiceRunner(context);
        runner.runDemo();
    }

    private static class ProductServiceRunner {
        private final InfyInvenTrackContext context;

        private ProductServiceRunner(InfyInvenTrackContext context) {
            this.context = context;
        }

        private void runDemo() {
            User newUser = new User("demoUser", "Demo@123", UserRole.CUSTOMER);
            System.out.println(context.getUserService().registerUserStatus(newUser));

            Product product = new Product(0, "USB Hub", "SKU-5000", 899.00, "hub.jpg",
                    "Accessories", "4-port USB hub", "Portify", 15);
            System.out.println(context.getProductService().createProduct(product, 1, UserRole.ADMIN));

            List<Product> products = context.getProductService()
                    .searchProducts("", "Accessories", null, null, 0, 5, "price", UserRole.CUSTOMER);
            System.out.println("Filtered products: " + products);

            System.out.println(context.getInventoryService().reserveStock("SKU-5000", 2, 2, UserRole.CUSTOMER));
            System.out.println("Total inventory value: "
                    + context.getInventoryService().calculateTotalInventoryValue(UserRole.ADMIN));
            System.out.println(context.getCategoryService()
                    .manageCategory(new Category("Gaming"), "create", UserRole.ADMIN));
        }
    }
}
