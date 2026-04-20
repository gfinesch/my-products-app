package it.eng.gen.ai.service;

import it.eng.gen.ai.Product;
import it.eng.gen.ai.exception.ProductNotFoundException;
import it.eng.gen.ai.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product create(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    public List<Product> list() {
        return productRepository.findAll();
    }

    @Transactional
    public Product update(Long id, Product payload) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existing.setName(payload.getName());
        existing.setPrice(payload.getPrice());
        existing.setQuantity(payload.getQuantity());

        return productRepository.save(existing);
    }
}
