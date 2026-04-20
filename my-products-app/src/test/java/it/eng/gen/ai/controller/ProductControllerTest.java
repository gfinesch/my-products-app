package it.eng.gen.ai.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.eng.gen.ai.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ProductControllerTest extends AbstractControllerTest {

        @Test
        void createShouldReturn201() throws Exception {
                String payload = """
                                {
                                  \"name\": \"Laptop\",
                                  \"price\": 999.90,
                                  \"quantity\": 5
                                }
                                """;

                mockMvc.perform(post("/api/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.name").value("Laptop"))
                                .andExpect(jsonPath("$.price").value(999.90))
                                .andExpect(jsonPath("$.quantity").value(5));
        }

        @Test
        void listShouldReturnExistingProducts() throws Exception {
                saveProduct("Phone", "499.99", 3);

                mockMvc.perform(get("/api/products"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").isNumber())
                                .andExpect(jsonPath("$[0].name").value("Phone"));
        }

        @Test
        void updateShouldReturn200() throws Exception {
                var saved = saveProduct("Tablet", "299.99", 2);

                String payload = """
                                {
                                  \"name\": \"Tablet Pro\",
                                  \"price\": 349.99,
                                  \"quantity\": 4
                                }
                                """;

                mockMvc.perform(put("/api/products/{id}", saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.name").value("Tablet Pro"))
                                .andExpect(jsonPath("$.price").value(349.99))
                                .andExpect(jsonPath("$.quantity").value(4));
        }

        @Test
        void updateWithMissingProductShouldReturn404() throws Exception {
                String payload = """
                                {
                                  \"name\": \"Ghost\",
                                  \"price\": 10.00,
                                  \"quantity\": 1
                                }
                                """;

                mockMvc.perform(put("/api/products/{id}", 9999)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        void createWithInvalidBodyShouldReturn400() throws Exception {
                String payload = """
                                {
                                  \"name\": \"\",
                                  \"price\": -1,
                                  \"quantity\": -2
                                }
                                """;

                mockMvc.perform(post("/api/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));
        }

        @Test
        void createWithTooManyPriceDecimalsShouldReturn400() throws Exception {
                String payload = """
                                {
                                  "name": "Laptop",
                                  "price": 999.999,
                                  "quantity": 5
                                }
                                """;

                mockMvc.perform(post("/api/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                                                                                                                .andExpect(jsonPath("$.message").value("Validation failed"))
                                                                                                                                .andExpect(jsonPath("$.details.price")
                                                                                                                                                                                                .value("price must have up to 17 integer digits and 2 decimal places"));
        }

                                @Test
                                void createWithUnknownPropertyShouldReturn400() throws Exception {
                                                                String payload = """
                                                                                                                                {
                                                                                                                                        "name": "Laptop",
                                                                                                                                        "price": 999.90,
                                                                                                                                        "quantity": 5,
                                                                                                                                        "admin": true
                                                                                                                                }
                                                                                                                                """;

                                                                mockMvc.perform(post("/api/products")
                                                                                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                                                                                .content(payload))
                                                                                                                                .andExpect(status().isBadRequest())
                                                                                                                                .andExpect(jsonPath("$.status").value(400))
                                                                                                                                .andExpect(jsonPath("$.message").value("Malformed request body"));
                                }

        @Test
        void updateWithInvalidPathIdShouldReturn400() throws Exception {
                String payload = objectMapper.writeValueAsString(new Product("Mouse", new BigDecimal("25.00"), 1));

                mockMvc.perform(put("/api/products/{id}", -1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));
        }

        @Test
        void updateWithNonNumericPathIdShouldReturn400AndMessage() throws Exception {
                String payload = """
                                {
                                        "name": "Mouse",
                                        "price": 25.00,
                                        "quantity": 1
                                }
                                """;

                mockMvc.perform(put("/api/products/{id}", "abc")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));
        }

        @Test
        void createWithMalformedJsonShouldReturn400() throws Exception {
                String payload = "{ \"name\": \"Broken\", \"price\": }";

                mockMvc.perform(post("/api/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));
        }

        @Test
        void responsesShouldContainSecurityHeaders() throws Exception {
                mockMvc.perform(get("/api/products"))
                                .andExpect(status().isOk())
                                .andExpect(header().string("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0"))
                                .andExpect(header().string("Pragma", "no-cache"))
                                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                                .andExpect(header().string("X-Frame-Options", "DENY"))
                                .andExpect(header().string("Referrer-Policy", "no-referrer"));
        }
}
