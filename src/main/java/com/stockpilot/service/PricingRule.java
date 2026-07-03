package com.stockpilot.service;

import java.math.BigDecimal;

@FunctionalInterface
public interface PricingRule {
    BigDecimal applyDiscount(BigDecimal totalAmount);
}