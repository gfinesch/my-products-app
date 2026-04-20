package it.eng.gen.ai.validator;

import it.eng.gen.ai.OrderStatus;
import it.eng.gen.ai.Product;
import it.eng.gen.ai.dto.CreateOrderRequest;
import org.springframework.stereotype.Component;

@Component
public class OrderValidator {

    public void validateCreateRequest(CreateOrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("order payload is required");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("order must contain at least one item");
        }
    }

    public void validateProductAvailability(Product product, int requestedQuantity) {
        if (product == null) {
            throw new IllegalArgumentException("product is required");
        }

        if (requestedQuantity > product.getQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for product id " + product.getId()
                            + ": requested " + requestedQuantity
                            + ", available " + product.getQuantity());
        }
    }

    public void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("order status is required");
        }

        if (currentStatus == null || currentStatus == newStatus) {
            return;
        }

        boolean validTransition = switch (currentStatus) {
            case CREATED -> newStatus == OrderStatus.PAID || newStatus == OrderStatus.CANCELLED;
            case PAID -> newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }
}