package com.infy.inventrack;

import org.junit.jupiter.api.BeforeEach;

public abstract class BaseIntegrationTest {
    protected InfyInvenTrackContext context;

    @BeforeEach
    void setUpContext() {
        context = new InfyInvenTrackContext("jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        context.initialize(true);
    }
}
