package it.eng.gen.ai.service;

import it.eng.gen.ai.Product;
import it.eng.gen.ai.exception.ProductNotFoundException;
import it.eng.gen.ai.repository.ProductRepository;
import it.eng.gen.ai.validator.ProductValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductValidator productValidator;

    public ProductService(ProductRepository productRepository, ProductValidator productValidator) {
        this.productRepository = productRepository;
        this.productValidator = productValidator;
    }

    @Transactional
    public Product create(Product product) {
        productValidator.validateForCreate(product);
        product.setId(null);
        return productRepository.save(product);
    }

    public List<Product> list() {
        return productRepository.findAll();
    }

    @Transactional
    public Product update(Long id, Product payload) {
        productValidator.validateForUpdate(payload);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existing.setName(payload.getName());
        existing.setPrice(payload.getPrice());
        existing.setQuantity(payload.getQuantity());

        return productRepository.save(existing);
    }
}
