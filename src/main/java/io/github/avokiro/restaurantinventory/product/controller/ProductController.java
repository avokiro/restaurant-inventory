package io.github.avokiro.restaurantinventory.product.controller;

import io.github.avokiro.restaurantinventory.product.dto.ProductDto;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import io.github.avokiro.restaurantinventory.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    List<ProductDto> getAll() {
        return productService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductDto create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request.name(), request.unitOfMeasure(), request.targetQuantity());
    }

    record ProductRequest(
            @NotBlank @Size(max = 255) String name,
            @NotNull UnitOfMeasure unitOfMeasure,
            @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal targetQuantity
    ) {
    }
}
