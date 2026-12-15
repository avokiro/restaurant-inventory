package io.github.avokiro.restaurantinventory.stock.controller;

import io.github.avokiro.restaurantinventory.stock.dto.Dashboard;
import io.github.avokiro.restaurantinventory.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {
    private final StockService stockService;

    @GetMapping
    Dashboard dashboard() {
        return stockService.dashboard();
    }

    @GetMapping("/stop-list")
    List<Dashboard.MenuItem> stopList() {
        return stockService.dashboard().dishes().stream()
                .filter(dish -> !dish.missing().isEmpty())
                .toList();
    }

    @GetMapping("/offers")
    List<Dashboard.Offer> offers() {
        return stockService.dashboard().offers();
    }
}
