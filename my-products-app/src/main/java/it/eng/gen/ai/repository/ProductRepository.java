package it.eng.gen.ai.repository;

import it.eng.gen.ai.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
