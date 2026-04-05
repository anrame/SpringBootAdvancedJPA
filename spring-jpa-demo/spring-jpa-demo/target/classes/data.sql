-- Seed data loaded on startup (Hibernate creates schema first via ddl-auto=create-drop)
-- Products
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Laptop Pro 15',    'Electronics', 1299.99, 50,  true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Wireless Mouse',   'Electronics',   29.99, 200, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('USB-C Hub',        'Electronics',   49.99, 150, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Mechanical Keyboard', 'Electronics', 89.99, 80, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Office Chair',     'Furniture',    299.99,  30, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Standing Desk',    'Furniture',    599.99,  20, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Desk Lamp',        'Furniture',     39.99, 100, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Java Textbook',    'Books',         59.99,  75, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Spring Boot Guide','Books',         44.99, 120, true,  CURRENT_TIMESTAMP);
INSERT INTO products (name, category, price, stock_quantity, active, created_at)
VALUES ('Old Monitor',      'Electronics',  199.99,   0, false, CURRENT_TIMESTAMP);
