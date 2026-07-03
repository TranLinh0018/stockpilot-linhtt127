CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL
);

MERGE INTO products KEY(sku) VALUES (1, 'AAA-1234', 'Sách Lập Trình Java', 'BOOK', 10.00, 100);
MERGE INTO products KEY(sku) VALUES (2, 'BBB-5678', 'Sách Thiết Kế SQL', 'BOOK', 20.00, 50);