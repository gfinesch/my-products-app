package it.eng.gen.ai.controller;

import it.eng.gen.ai.dto.CreateProductRequest;
import it.eng.gen.ai.dto.ProductResponse;
import it.eng.gen.ai.dto.UpdateProductRequest;
import it.eng.gen.ai.mapper.ProductMapper;
import it.eng.gen.ai.service.ProductService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody CreateProductRequest request) {
        var created = productService.create(productMapper.toEntity(request));
        return productMapper.toResponse(created);
    }

    @GetMapping
    public List<ProductResponse> list() {
        return productService.list()
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable @Positive(message = "id must be greater than zero") Long id,
                                  @Valid @RequestBody UpdateProductRequest request) {
        var updated = productService.update(id, productMapper.toEntity(request));
        return productMapper.toResponse(updated);
    }
}
