package com.stockpilot;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.stockpilot.model.Product;
import com.stockpilot.repository.ProductRepositoryImpl;
import com.stockpilot.service.OrderService;
import com.stockpilot.service.AnalyticsService;
import com.stockpilot.concurrent.FlashSaleSimulator;

public class Main {
    private static final String DB_URL = "jdbc:h2:./stockpilot_db;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";

    public static void main(String[] args) {
        System.out.println("====== HỆ THỐNG STOCKPILOT BACKEND ======");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, "sa", "")) {
            ProductRepositoryImpl productRepository = new ProductRepositoryImpl(conn);
            OrderService orderService = new OrderService(conn);
            AnalyticsService analyticsService = new AnalyticsService();

            // 1. Giả lập tính năng đặt hàng thông thường qua Transaction
            System.out.println("\n--- Thực hiện đặt hàng thông thường ---");
            Map<String, Integer> cart = new HashMap<>();
            cart.put("AAA-1234", 5);
            orderService.checkout(cart, total -> total.multiply(new BigDecimal("0.90"))); // Giảm giá 10%

            // 2. Sử dụng Java Streams để in báo cáo
            System.out.println("\n--- Báo cáo giá trị kho hàng theo danh mục ---");
            List<Product> allProducts = productRepository.findAll();
            analyticsService.getTotalValueByCategory(allProducts)
                    .forEach((category, val) -> System.out.println(category + " : $" + val));

            // 3. Giả lập Flash Sale đồng thời để test Concurrency
            System.out.println("\n--- Bắt đầu cuộc chiến Flash Sale (Đồng thời) ---");
            FlashSaleSimulator simulator = new FlashSaleSimulator(productRepository);
            simulator.runSimulation("BBB-5678", 15); // Giả lập 15 yêu cầu mua đồng thời

        } catch (Exception e) {
            System.err.println("Hệ thống gặp lỗi nghiêm trọng: " + e.getMessage());
        }
    }
}
