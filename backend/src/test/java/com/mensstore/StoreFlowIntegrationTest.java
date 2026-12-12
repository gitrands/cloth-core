package com.mensstore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StoreFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEcommerceFlowWorks() throws Exception {
        // 1. Catalog is seeded and searchable
        MvcResult catalogRes = mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode products = objectMapper.readTree(catalogRes.getResponse().getContentAsString());
        assertThat(products.size()).isGreaterThanOrEqualTo(10);
        long firstProductId = products.get(0).get("id").asLong();

        mockMvc.perform(get("/api/products").param("q", "Oxford"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Classic Oxford Button-Down Shirt"));

        mockMvc.perform(get("/api/products/" + firstProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstProductId));

        // 2. Register user and get JWT
        MvcResult authRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Alex Mercer","email":"alex@example.com","password":"password123"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String token = objectMapper.readTree(authRes.getResponse().getContentAsString())
                .get("token").asText();

        // 3. Add item to cart
        MvcResult cartRes = mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"productId": %d, "size": "M", "quantity": 2}
                        """.formatted(firstProductId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andReturn();

        long cartItemId = objectMapper.readTree(cartRes.getResponse().getContentAsString())
                .get("items").get(0).get("id").asLong();

        // Update cart quantity
        mockMvc.perform(put("/api/cart/items/" + cartItemId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"quantity": 3}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(3));

        // 4. Dummy checkout -> CONFIRMED + PAID, cart emptied
        mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"shippingAddress":"123 Main St, New York"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentStatus").value("PAID"))
                .andExpect(jsonPath("$.items.length()").value(1));

        // Cart should now be empty
        mockMvc.perform(get("/api/cart")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(0));

        // Order history should contain 1 order
        mockMvc.perform(get("/api/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
