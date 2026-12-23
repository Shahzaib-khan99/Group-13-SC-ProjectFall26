CREATE TABLE IF NOT EXISTS users (
    user_id        INT PRIMARY KEY AUTO_INCREMENT,
    username       VARCHAR(20)  NOT NULL UNIQUE,
    password_hash  CHAR(64)     NOT NULL,
    full_name      VARCHAR(40)  NOT NULL
);
CREATE TABLE IF NOT EXISTS admins (
    admin_id       INT PRIMARY KEY AUTO_INCREMENT,
    username       VARCHAR(20)  NOT NULL UNIQUE,
    password_hash  CHAR(64)     NOT NULL,
    full_name      VARCHAR(40)  NOT NULL,
    created_at     DATETIME     NOT NULL
);
CREATE TABLE IF NOT EXISTS categories (
    category_id    INT PRIMARY KEY AUTO_INCREMENT,
    category_name  VARCHAR(30)  NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS items (
    item_id        INT PRIMARY KEY AUTO_INCREMENT,
    category_id    INT           NOT NULL,
    item_name      VARCHAR(40)   NOT NULL UNIQUE,
    description    VARCHAR(120),
    price          DECIMAL(8,2)  NOT NULL CHECK (price > 0),
    available      CHAR(1)       NOT NULL CHECK (available IN ('Y','N')),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);
CREATE TABLE IF NOT EXISTS areas (
    area_id          INT PRIMARY KEY AUTO_INCREMENT,
    area_name        VARCHAR(40)  NOT NULL,
    zone             VARCHAR(40)  NOT NULL,
    delivery_charge  DECIMAL(8,2) NOT NULL,
    served           CHAR(1)      NOT NULL CHECK (served IN ('Y','N'))
);
CREATE TABLE IF NOT EXISTS orders (
    order_id         INT PRIMARY KEY AUTO_INCREMENT,
    order_no         VARCHAR(20)  NOT NULL UNIQUE,
    username         VARCHAR(20)  NOT NULL,
    customer_name    VARCHAR(40)  NOT NULL,
    phone            VARCHAR(12)  NOT NULL,
    house            VARCHAR(10)  NOT NULL,
    street           VARCHAR(40)  NOT NULL,
    city             VARCHAR(20)  NOT NULL,
    area             VARCHAR(40)  NOT NULL,
    order_type       VARCHAR(20)  NOT NULL,
    order_status     VARCHAR(25)  NOT NULL,
    delivery_when    VARCHAR(40)  NOT NULL,
    items_total      DECIMAL(10,2) NOT NULL,
    delivery_charges DECIMAL(8,2)  NOT NULL,
    discount         DECIMAL(10,2) NOT NULL,
    final_amount     DECIMAL(10,2) NOT NULL,
    created_at       DATETIME      NOT NULL,
    FOREIGN KEY (username) REFERENCES users(username)
);
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id  INT PRIMARY KEY AUTO_INCREMENT,
    order_id       INT           NOT NULL,
    item_name      VARCHAR(40)   NOT NULL,
    unit_price     DECIMAL(8,2)  NOT NULL,
    quantity       INT           NOT NULL CHECK (quantity BETWEEN 1 AND 20),
    subtotal       DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);
CREATE TABLE IF NOT EXISTS payments (
    payment_id   INT PRIMARY KEY AUTO_INCREMENT,
    payment_no   VARCHAR(25)   NOT NULL,
    order_id     INT           NOT NULL,
    method       VARCHAR(20)   NOT NULL,
    details      VARCHAR(10)   NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    status       VARCHAR(12)   NOT NULL,
    receipt_no   VARCHAR(25),
    salesman     VARCHAR(40),
    paid_at      DATETIME      NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);
CREATE TABLE IF NOT EXISTS deliveries (
    delivery_id      INT PRIMARY KEY AUTO_INCREMENT,
    order_id         INT          NOT NULL,
    delivery_status  VARCHAR(25)  NOT NULL,
    changed_at       DATETIME     NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);
