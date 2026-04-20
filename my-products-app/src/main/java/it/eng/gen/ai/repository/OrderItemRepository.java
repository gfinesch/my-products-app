package it.eng.gen.ai.repository;

import it.eng.gen.ai.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
