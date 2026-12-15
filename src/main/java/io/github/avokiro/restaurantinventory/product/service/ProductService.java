package io.github.avokiro.restaurantinventory.product.service;

import io.github.avokiro.restaurantinventory.product.dto.ProductDto;
import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.exception.ProductAlreadyExistsException;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import io.github.avokiro.restaurantinventory.util.ConstraintViolationUtils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public void create(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        create(name, unitOfMeasure, BigDecimal.ZERO);
    }

    public ProductDto create(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure, BigDecimal target) {
        var product = Product.create(name, unitOfMeasure);

        product.changeTarget(target);

        try {
            return ProductDto.from(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException exception) {
            if (ConstraintViolationUtils.isConstraintViolation(exception, "idx_product_name")) {
                throw new ProductAlreadyExistsException("Продукт с таким названием уже есть", exception);
            }

            throw exception;
        }
    }

    public void delete(@NonNull Integer id) {
        productRepository.deleteById(id);
    }

    public List<ProductDto> getAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductDto::from)
                .toList();
    }
}
