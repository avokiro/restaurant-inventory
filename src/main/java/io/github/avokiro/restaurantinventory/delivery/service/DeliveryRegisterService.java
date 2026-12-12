package io.github.avokiro.restaurantinventory.delivery.service;

import io.github.avokiro.restaurantinventory.delivery.dto.DeliveryItemDto;
import io.github.avokiro.restaurantinventory.delivery.entity.Delivery;
import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import io.github.avokiro.restaurantinventory.delivery.exception.DeliveryAlreadyExistsException;
import io.github.avokiro.restaurantinventory.delivery.repository.DeliveryRepository;
import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class DeliveryRegisterService {
    DeliveryRepository deliveryRepository;
    ProductRepository productRepository;

    public void register(int number, List<DeliveryItemDto> itemDtos) {
        var products = loadProducts(itemDtos);
        var items = createDeliveryItems(itemDtos, products);
        var delivery = Delivery.create(number, items);

        saveDelivery(delivery);
    }

    private Map<Integer, Product> loadProducts(List<DeliveryItemDto> itemDtos) {
        var productIds = itemDtos.stream()
                .map(DeliveryItemDto::productId)
                .collect(Collectors.toSet());

        return productRepository.findAllById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, product -> product));
    }

    private Set<DeliveryItem> createDeliveryItems(
            List<DeliveryItemDto> itemDtos,
            Map<Integer, Product> productsById
    ) {
        return itemDtos.stream()
                .map(dto -> DeliveryItem.create(
                        dto.amount(),
                        dto.expiresAt(),
                        productsById.get(dto.productId())
                ))
                .collect(Collectors.toSet());
    }

    private void saveDelivery(Delivery delivery) {
        try {
            deliveryRepository.saveAndFlush(delivery);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException ce) {
                var constraintName = ce.getConstraintName();

                if (constraintName != null && constraintName.equals("idx_delivery_number")) {
                    throw new DeliveryAlreadyExistsException("Delivery is already exists", exception);
                }
            }

            throw exception;
        }
    }
}
