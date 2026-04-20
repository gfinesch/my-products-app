package it.eng.gen.ai.controller;

import it.eng.gen.ai.Order;
import it.eng.gen.ai.dto.CreateOrderRequest;
import it.eng.gen.ai.dto.OrderResponse;
import it.eng.gen.ai.dto.UpdateOrderStatusRequest;
import it.eng.gen.ai.mapper.OrderMapper;
import it.eng.gen.ai.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        Order created = orderService.create(request);
        return orderMapper.toResponse(created);
    }

    @GetMapping
    public List<OrderResponse> list() {
        return orderService.list()
                .stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable @Positive(message = "id must be greater than zero") Long id) {
        return orderMapper.toResponse(orderService.getById(id));
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable @Positive(message = "id must be greater than zero") Long id,
                                      @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderMapper.toResponse(orderService.updateStatus(id, request.getStatus()));
    }
}
