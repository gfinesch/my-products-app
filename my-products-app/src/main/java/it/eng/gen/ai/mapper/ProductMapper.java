package it.eng.gen.ai.mapper;

import it.eng.gen.ai.Product;
import it.eng.gen.ai.dto.ProductRequest;
import it.eng.gen.ai.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        return new Product(request.getName(), request.getPrice(), request.getQuantity());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getQuantity());
    }
}
