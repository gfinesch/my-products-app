package it.eng.gen.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.eng.gen.ai.Product;
import it.eng.gen.ai.repository.OrderItemRepository;
import it.eng.gen.ai.repository.OrderRepository;
import it.eng.gen.ai.repository.ProductRepository;
import java.io.IOException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
abstract class AbstractControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ProductRepository productRepository;

    @Autowired
    protected OrderRepository orderRepository;

    @Autowired
    protected OrderItemRepository orderItemRepository;

    @BeforeEach
    void clearDatabase() {
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    protected Product saveProduct(String name, String price, int quantity) {
        return productRepository.save(new Product(name, new BigDecimal(price), quantity));
    }

    protected Long extractId(String responseBody) throws IOException {
        return objectMapper.readTree(responseBody).get("id").asLong();
    }
}