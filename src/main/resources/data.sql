INSERT INTO users (first_name, last_name, email, phone_number, is_active, created_at, created_by, version)
VALUES
    ('John', 'Doe', 'john.doe@example.com', '+1234567890', 1, NOW(), 'system', 0),
    ('Jane', 'Smith', 'jane.smith@example.com', '+1234567891', 1, NOW(), 'system', 0),
    ('Bob', 'Johnson', 'bob.johnson@example.com', '+1234567892', 1, NOW(), 'system', 0);

INSERT INTO products (name, description, price, stock_quantity, category, sku, is_active, created_at, created_by, version)
VALUES
    ('Laptop', 'High-performance laptop', 999.99, 50, 'Electronics', 'LAP-001', 1, NOW(), 'system', 0),
    ('Mouse', 'Wireless mouse', 29.99, 100, 'Electronics', 'MOU-001', 1, NOW(), 'system', 0),
    ('Keyboard', 'Mechanical keyboard', 79.99, 75, 'Electronics', 'KEY-001', 1, NOW(), 'system', 0),
    ('Monitor', '27-inch 4K monitor', 399.99, 30, 'Electronics', 'MON-001', 1, NOW(), 'system', 0);

SELECT '========================================' AS '';
SELECT 'Data Insertion Complete!' AS '';
SELECT CONCAT('Users: ', COUNT(*)) AS 'Summary' FROM users;
SELECT CONCAT('Products: ', COUNT(*)) AS 'Summary' FROM products;