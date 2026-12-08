CREATE TABLE stock_items (
    sku VARCHAR(64) PRIMARY KEY,
    quantity INTEGER NOT NULL CHECK (quantity >= 0)
);
