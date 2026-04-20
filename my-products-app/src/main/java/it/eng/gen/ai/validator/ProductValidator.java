package it.eng.gen.ai.validator;

import it.eng.gen.ai.Product;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class ProductValidator {

    public void validateForCreate(Product product) {
        validate(product);
    }

    public void validateForUpdate(Product product) {
        validate(product);
    }

    private void validate(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("product payload is required");
        }

        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("product name is required");
        }

        if (product.getPrice() == null) {
            throw new IllegalArgumentException("product price is required");
        }

        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("product price must be greater than zero");
        }

        if (product.getPrice().scale() > 2) {
            throw new IllegalArgumentException("product price cannot have more than 2 decimal places");
        }

        if (product.getQuantity() < 0) {
            throw new IllegalArgumentException("product quantity must be zero or greater");
        }
    }
}