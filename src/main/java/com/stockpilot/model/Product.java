package com.stockpilot.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {
    private Long id;
    private String sku; 
    private String name;
    private String category;
    private BigDecimal price;
    private int stockQuantity;

    private static final String SKU_REGEX = "^[A-Z]{3}-\\d{4}$";

    public Product(Long id, String sku, String name, String category, BigDecimal price, int stockQuantity) {
        if (!sku.matches(SKU_REGEX)) {
            throw new IllegalArgumentException("Mã SKU không hợp lệ! Định dạng chuẩn phải là: AAA-1234");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không thể âm.");
        }
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(sku, product.sku);
    }

    @Override
    public int hashCode() { return Objects.hash(sku); }

    @Override
    public String toString() {
        return String.format("Product[ID=%d, SKU=%s, Name=%s, Category=%s, Price=$%s, Stock=%d]", 
                id, sku, name, category, price, stockQuantity);
    }
}