package com.stockpilot.service;

import com.stockpilot.model.Product;
import com.stockpilot.exception.InsufficientStockException;
import com.stockpilot.exception.ProductNotFoundException;
import com.stockpilot.repository.ProductRepositoryImpl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public class OrderService {
    private final Connection connection;
    private final ProductRepositoryImpl productRepository;

    public OrderService(Connection connection) {
        this.connection = connection;
        this.productRepository = new ProductRepositoryImpl(connection);
    }

    public void checkout(Map<String, Integer> cart, PricingRule discountPolicy) throws SQLException {
        try {
            connection.setAutoCommit(false);

            BigDecimal totalAmount = BigDecimal.ZERO;

            for (Map.Entry<String, Integer> entry : cart.entrySet()) {
                String sku = entry.getKey();
                int requestedQty = entry.getValue();

                Product product = productRepository.findBySku(sku)
                        .orElseThrow(() -> new ProductNotFoundException("Không tìm thấy sản phẩm có SKU: " + sku));

                if (product.getStockQuantity() < requestedQty) {
                    throw new InsufficientStockException("Sản phẩm " + sku + " không đủ hàng trong kho.");
                }

                product.setStockQuantity(product.getStockQuantity() - requestedQty);
                productRepository.update(product);

                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(requestedQty));
                totalAmount = totalAmount.add(itemTotal);
            }

            BigDecimal finalAmount = discountPolicy.applyDiscount(totalAmount);
            System.out.println("Đơn hàng thành công! Tổng tiền sau chiết khấu: $" + finalAmount);

            connection.commit();

        } catch (Exception e) {
            connection.rollback();
            System.err.println("Transaction thất bại, hệ thống khôi phục dữ liệu: " + e.getMessage());
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}