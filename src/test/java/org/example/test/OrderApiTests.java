package org.example.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrderApiTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listsFiveInitialOrders() throws Exception {
        mvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].product").value("Keyboard"))
                .andExpect(jsonPath("$[0].quantity").value(1))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].product").value("Mouse"))
                .andExpect(jsonPath("$[1].quantity").value(2))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].product").value("Monitor"))
                .andExpect(jsonPath("$[2].quantity").value(1))
                .andExpect(jsonPath("$[3].id").value(4))
                .andExpect(jsonPath("$[3].product").value("Webcam"))
                .andExpect(jsonPath("$[3].quantity").value(2))
                .andExpect(jsonPath("$[4].id").value(5))
                .andExpect(jsonPath("$[4].product").value("Headphones"))
                .andExpect(jsonPath("$[4].quantity").value(1));
    }

    // Characterizes the intentional interview bug; a fixed repository should keep all seven orders.
    @Test
    void creatingAnotherOrderOverwritesThePreviousOrder() throws Exception {
        create("{\"product\":\"Desk Lamp\",\"quantity\":1}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/orders/6"))
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.product").value("Desk Lamp"));

        mvc.perform(get("/orders/1")).andExpect(status().isNotFound());
        mvc.perform(get("/orders/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product").value("Desk Lamp"));

        create("{\"product\":\"Notebook\",\"quantity\":2}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/orders/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.product").value("Notebook"));

        mvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].product").value("Notebook"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[3].id").value(4))
                .andExpect(jsonPath("$[4].id").value(5));

        mvc.perform(get("/orders/6")).andExpect(status().isNotFound());
        mvc.perform(get("/orders/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product").value("Notebook"));
    }

    @Test
    void unknownOrderReturnsNotFound() throws Exception {
        mvc.perform(get("/orders/999")).andExpect(status().isNotFound());
    }

    @Test
    void nonPositiveIdReturnsBadRequest() throws Exception {
        mvc.perform(get("/orders/0")).andExpect(status().isBadRequest());
    }

    @Test
    void invalidOrderReturnsBadRequest() throws Exception {
        create("{\"quantity\":1}").andExpect(status().isBadRequest());
        create("{\"product\":\"   \",\"quantity\":1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Product is required"));
        create("{\"product\":\"" + "x".repeat(256) + "\",\"quantity\":1}").andExpect(status().isBadRequest());
        create("{\"product\":\"Mouse\",\"quantity\":0}").andExpect(status().isBadRequest());
        create("{\"product\":\"Mouse\",\"quantity\":1001}").andExpect(status().isBadRequest());

        mvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].product").value("Keyboard"));
    }

    private ResultActions create(String body) throws Exception {
        return mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
