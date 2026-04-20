package it.eng.gen.ai.repository;

import it.eng.gen.ai.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = {"items", "items.product"})
	List<Order> findAll();

	@EntityGraph(attributePaths = {"items", "items.product"})
	Optional<Order> findById(Long id);
}
