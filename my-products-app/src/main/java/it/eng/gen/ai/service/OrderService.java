package it.eng.gen.ai.service;

import it.eng.gen.ai.Order;
import it.eng.gen.ai.OrderItem;
import it.eng.gen.ai.OrderStatus;
import it.eng.gen.ai.Product;
import it.eng.gen.ai.dto.CreateOrderItemRequest;
import it.eng.gen.ai.dto.CreateOrderRequest;
import it.eng.gen.ai.exception.OrderNotFoundException;
import it.eng.gen.ai.exception.ProductNotFoundException;
import it.eng.gen.ai.repository.OrderRepository;
import it.eng.gen.ai.repository.ProductRepository;
import it.eng.gen.ai.validator.OrderValidator;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderValidator orderValidator;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        OrderValidator orderValidator) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderValidator = orderValidator;
    }

    @Transactional
    public Order create(CreateOrderRequest request) {
        orderValidator.validateCreateRequest(request);

        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(itemRequest.getProductId()));

            orderValidator.validateProductAvailability(product, itemRequest.getQuantity());

            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(unitPrice);
            item.setLineTotal(lineTotal);

            order.addItem(item);
            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public List<Order> list() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        orderValidator.validateStatusTransition(existing.getStatus(), status);

        existing.setStatus(status);
        orderRepository.save(existing);
        return orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
