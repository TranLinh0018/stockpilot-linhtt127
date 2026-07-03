package com.stockpilot.concurrent;

import com.stockpilot.model.Product;
import com.stockpilot.repository.ProductRepositoryImpl;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class FlashSaleSimulator {
    private final ProductRepositoryImpl productRepository;
    private final ReentrantLock lock = new ReentrantLock();

    public FlashSaleSimulator(ProductRepositoryImpl productRepository) {
        this.productRepository = productRepository;
    }

    public void runSimulation(String sku, int numConcurrentOrders) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 0; i < numConcurrentOrders; i++) {
            executor.execute(() -> {
                lock.lock();
                try {
                    Product product = productRepository.findBySku(sku).orElseThrow();
                    if (product.getStockQuantity() > 0) {
                        product.setStockQuantity(product.getStockQuantity() - 1);
                        productRepository.update(product);
                        System.out.println(Thread.currentThread().getName() + " đặt mua thành công! Tồn kho còn: " + product.getStockQuantity());
                    } else {
                        System.out.println(Thread.currentThread().getName() + " thất bại: Đã hết hàng!");
                    }
                } finally {
                    lock.unlock();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
    }
}