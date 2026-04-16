package com.infy.inventrack;

import com.infy.inventrack.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryServiceTest extends BaseIntegrationTest {
    @Test
    void shouldReserveStockWhenAvailable() {
        String status = context.getInventoryService().reserveStock("SKU-1001", 2, 2, UserRole.CUSTOMER);

        assertEquals("200 - stock with [2] is reserved", status);
        assertEquals(10, context.getInventoryService().getStockBySKU("SKU-1001", UserRole.CUSTOMER));
    }

    @Test
    void shouldReturnConflictWhenStockInsufficient() {
        String status = context.getInventoryService().reserveStock("SKU-1002", 10, 2, UserRole.CUSTOMER);

        assertEquals("409 - insufficient stock", status);
    }

    @Test
    void shouldCalculateTotalInventoryValue() {
        double total = context.getInventoryService().calculateTotalInventoryValue(UserRole.ADMIN);

        assertTrue(total > 0);
    }
}
