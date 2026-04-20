package it.eng.gen.ai.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class OrderControllerTest extends AbstractControllerTest {

        @Test
        void createShouldReturn201() throws Exception {
                var saved = saveProduct("Keyboard", "49.90", 10);

                String payload = """
                                {
                                  "items": [
                                    { "productId": %d, "quantity": 2 }
                                  ]
                                }
                                """.formatted(saved.getId());

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.status").value("CREATED"))
                                .andExpect(jsonPath("$.items[0].productName").value("Keyboard"))
                                .andExpect(jsonPath("$.totalAmount").value(99.80));
        }

        @Test
        void listShouldReturnExistingOrders() throws Exception {
                var saved = saveProduct("Desk", "100.00", 2);

                String payload = """
                                {
                                  "items": [
                                    { "productId": %d, "quantity": 1 }
                                  ]
                                }
                                """.formatted(saved.getId());

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/orders"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").isNumber())
                                .andExpect(jsonPath("$[0].status").value("CREATED"));
        }

        @Test
        void getByIdShouldReturn200() throws Exception {
                var saved = saveProduct("Monitor", "250.00", 3);

                String payload = """
                                {
                                  "items": [
                                    { "productId": %d, "quantity": 1 }
                                  ]
                                }
                                """.formatted(saved.getId());

                String createResponse = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                Long orderId = extractId(createResponse);

                mockMvc.perform(get("/api/orders/{id}", orderId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(orderId))
                                .andExpect(jsonPath("$.items[0].productName").value("Monitor"));
        }

        @Test
        void updateStatusShouldReturn200() throws Exception {
                var saved = saveProduct("Chair", "80.00", 6);

                String createPayload = """
                                {
                                  "items": [
                                    { "productId": %d, "quantity": 1 }
                                  ]
                                }
                                """.formatted(saved.getId());

                String createResponse = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createPayload))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                Long orderId = extractId(createResponse);

                String patchPayload = """
                                {
                                  "status": "PAID"
                                }
                                """;

                mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(patchPayload))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(orderId))
                                .andExpect(jsonPath("$.status").value("PAID"));
        }

        @Test
        void getMissingOrderShouldReturn404() throws Exception {
                mockMvc.perform(get("/api/orders/{id}", 9999))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        void createWithInvalidBodyShouldReturn400() throws Exception {
                String payload = """
                                {
                                  "items": []
                                }
                                """;

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400));
        }

        @Test
        void createWithInvalidItemShouldReturn400AndValidationDetails() throws Exception {
                String payload = """
                                {
                                        "items": [
                                                { "productId": 0, "quantity": 0 }
                                        ]
                                }
                                """;

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.message").value("Validation failed"))
                                .andExpect(jsonPath("$.details['items[0].productId']")
                                                .value("productId must be greater than zero"))
                                .andExpect(jsonPath("$.details['items[0].quantity']")
                                                .value("quantity must be at least 1"));
        }

        @Test
        void createWithInsufficientStockShouldReturn400() throws Exception {
                var saved = saveProduct("Keyboard", "49.90", 1);

                String payload = """
                                {
                                        "items": [
                                                { "productId": %d, "quantity": 2 }
                                        ]
                                }
                                """.formatted(saved.getId());

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.message").value("requested quantity is not available"));
        }

        @Test
        void updateStatusWithInvalidTransitionShouldReturn400() throws Exception {
                var saved = saveProduct("Chair", "80.00", 6);

                String createPayload = """
                                {
                                        "items": [
                                                { "productId": %d, "quantity": 1 }
                                        ]
                                }
                                """.formatted(saved.getId());

                String createResponse = mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createPayload))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                Long orderId = extractId(createResponse);

                String patchPayload = """
                                {
                                        "status": "SHIPPED"
                                }
                                """;

                mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(patchPayload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.message").value("order status transition is not allowed"));
        }

        @Test
        void createWithTooManyItemsShouldReturn400() throws Exception {
                StringBuilder items = new StringBuilder();
                for (int index = 0; index < 51; index++) {
                        if (index > 0) {
                                items.append(',');
                        }
                        items.append("{ \"productId\": 1, \"quantity\": 1 }");
                }

                String payload = """
                                {
                                  "items": [%s]
                                }
                                """.formatted(items);

                mockMvc.perform(post("/api/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.details.items").value("items must not exceed 50 entries"));
        }
}
