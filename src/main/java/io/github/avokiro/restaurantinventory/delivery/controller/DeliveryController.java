package io.github.avokiro.restaurantinventory.delivery.controller;

import io.github.avokiro.restaurantinventory.delivery.dto.DeliveryRegisterRequest;
import io.github.avokiro.restaurantinventory.delivery.service.DeliveryRegisterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryRegisterService deliveryRegisterService;

    @PostMapping("/register")
    ResponseEntity<Void> register(@Valid @RequestBody DeliveryRegisterRequest request) {
        deliveryRegisterService.register(request.number(), request.items());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
