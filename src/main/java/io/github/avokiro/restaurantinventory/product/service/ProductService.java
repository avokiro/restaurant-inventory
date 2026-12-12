package io.github.avokiro.restaurantinventory.product.service;

import io.github.avokiro.restaurantinventory.delivery.exception.DeliveryAlreadyExistsException;
import io.github.avokiro.restaurantinventory.product.dto.ProductDto;
import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public void create(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        var product = Product.create(name, unitOfMeasure);

        try {
            productRepository.save(product);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException ce) {
                var constraintName = ce.getConstraintName();

                if (constraintName != null && constraintName.equals("uk_product_name")) {
                    throw new DeliveryAlreadyExistsException("Product is already exists", exception);
                }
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
