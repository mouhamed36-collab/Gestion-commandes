PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS client (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    firstname TEXT NOT NULL CHECK (length(firstname) <= 100),
    lastname TEXT NOT NULL CHECK (length(lastname) <= 100),
    email TEXT NOT NULL CHECK (length(email) <= 150),
    CONSTRAINT uq_client_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS product (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL CHECK (length(name) <= 150),
    price REAL NOT NULL,
    CONSTRAINT chk_product_price_nonnegative CHECK (price >= 0)
);

CREATE TABLE IF NOT EXISTS orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_date TEXT NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    total_price REAL NOT NULL DEFAULT 0.00,
    client_id INTEGER NOT NULL,
    CONSTRAINT chk_order_quantity_nonnegative CHECK (quantity >= 0),
    CONSTRAINT chk_order_total_nonnegative CHECK (total_price >= 0),
    CONSTRAINT fk_orders_client FOREIGN KEY (client_id)
        REFERENCES client (id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_orders_client_id ON orders (client_id);

CREATE TABLE IF NOT EXISTS order_details (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    price REAL NOT NULL,
    quantity INTEGER NOT NULL,
    order_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    CONSTRAINT chk_order_detail_price_nonnegative CHECK (price >= 0),
    CONSTRAINT chk_order_detail_quantity_positive CHECK (quantity > 0),
    CONSTRAINT fk_order_details_order FOREIGN KEY (order_id)
        REFERENCES orders (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_order_details_product FOREIGN KEY (product_id)
        REFERENCES product (id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_order_details_order_id ON order_details (order_id);
CREATE INDEX IF NOT EXISTS idx_order_details_product_id ON order_details (product_id);