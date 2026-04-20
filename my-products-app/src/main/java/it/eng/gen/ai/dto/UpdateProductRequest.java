package it.eng.gen.ai.dto;

import java.math.BigDecimal;

public class UpdateProductRequest extends ProductRequest {

    public UpdateProductRequest() {
    }

    public UpdateProductRequest(String name, BigDecimal price, int quantity) {
        super(name, price, quantity);
    }
}
