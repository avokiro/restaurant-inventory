package io.github.avokiro.restaurantinventory.delivery.service;

import io.github.avokiro.restaurantinventory.delivery.dto.DeliveryItemDto;
import io.github.avokiro.restaurantinventory.delivery.entity.Delivery;
import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import io.github.avokiro.restaurantinventory.delivery.exception.DeliveryAlreadyExistsException;
import io.github.avokiro.restaurantinventory.delivery.repository.DeliveryRepository;
import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.exception.ProductNotFoundException;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import io.github.avokiro.restaurantinventory.util.ConstraintViolationUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class DeliveryRegisterService {
    DeliveryRepository deliveryRepository;
    ProductRepository productRepository;

    @Transactional
    public void register(int number, List<DeliveryItemDto> itemDtos) {
        var products = loadProducts(itemDtos);
        var receivedAt = Instant.now();
        var items = createDeliveryItems(itemDtos, products, receivedAt);
        var delivery = Delivery.create(number, items, receivedAt);

        saveDelivery(delivery);
    }

    private Map<Integer, Product> loadProducts(List<DeliveryItemDto> itemDtos) {
        var productIds = itemDtos.stream()
                .map(DeliveryItemDto::productId)
                .collect(Collectors.toSet());

        var productsById = productRepository.findAllById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        var missingIds = new HashSet<>(productIds);
        missingIds.removeAll(productsById.keySet());

        if (!missingIds.isEmpty()) {
            throw new ProductNotFoundException(missingIds);
        }

        return productsById;
    }

    private Set<DeliveryItem> createDeliveryItems(
            List<DeliveryItemDto> itemDtos,
            Map<Integer, Product> productsById,
            Instant receivedAt
    ) {
        return itemDtos.stream()
                .map(dto -> DeliveryItem.create(
                        dto.amount(),
                        dto.expiryFrom(receivedAt),
                        productsById.get(dto.productId())
                ))
                .collect(Collectors.toSet());
    }

    private void saveDelivery(Delivery delivery) {
        try {
            deliveryRepository.saveAndFlush(delivery);
        } catch (DataIntegrityViolationException exception) {
            if (ConstraintViolationUtils.isConstraintViolation(exception, "idx_delivery_number")) {
                throw new DeliveryAlreadyExistsException("Поставка с таким номером уже есть", exception);
            }

            throw exception;
        }
    }
}
