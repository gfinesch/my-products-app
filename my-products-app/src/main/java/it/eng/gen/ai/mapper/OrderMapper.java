package it.eng.gen.ai.mapper;

import it.eng.gen.ai.Order;
import it.eng.gen.ai.OrderItem;
import it.eng.gen.ai.dto.OrderItemResponse;
import it.eng.gen.ai.dto.OrderResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .collect(Collectors.toList());

        return new OrderResponse(order.getId(), order.getStatus().getValue(), order.getTotalAmount(), items);
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal());
    }
}
