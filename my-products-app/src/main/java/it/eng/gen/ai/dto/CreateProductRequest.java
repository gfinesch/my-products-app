package it.eng.gen.ai.dto;

import java.math.BigDecimal;

public class CreateProductRequest extends ProductRequest {

    public CreateProductRequest() {
    }

    public CreateProductRequest(String name, BigDecimal price, int quantity) {
        super(name, price, quantity);
    }
}
