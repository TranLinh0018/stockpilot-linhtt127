package com.stockpilot.service;

import com.stockpilot.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {

    public List<Product> getLowStockProducts(List<Product> products, int threshold) {
        return products.stream()
                .filter(p -> p.getStockQuantity() < threshold)
                .sorted((p1, p2) -> Integer.compare(p1.getStockQuantity(), p2.getStockQuantity()))
                .collect(Collectors.toList());
    }

    public Map<String, BigDecimal> getTotalValueByCategory(List<Product> products) {
        return products.stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStockQuantity())),
                                BigDecimal::add
                        )
                ));
    }
}