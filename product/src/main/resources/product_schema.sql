--CREATE DATABASE sf_product WITH OWNER = postgres ENCODING = 'UTF8' CONNECTION LIMIT = -1 IS_TEMPLATE = False;

    
CREATE TABLE category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL UNIQUE,
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP NOT NULL DEFAULT now(),
    active       BOOLEAN DEFAULT true
);

CREATE TABLE products (
    id           BIGSERIAL PRIMARY KEY,
    seller_id    BIGINT NOT NULL,
    category_id  BIGINT NOT NULL,
    name         VARCHAR(255) NOT NULL,
    description  TEXT,
    price        NUMERIC(12,2) NOT NULL,
    active       BOOLEAN DEFAULT true,
    created_at   TIMESTAMP NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_product_category
        FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE INDEX idx_products_name ON products (name);

CREATE INDEX idx_products_name_fts ON products USING GIN (to_tsvector('english', name));

CREATE TABLE product_image (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    image_data BYTEA NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_name VARCHAR(255),
    file_size BIGINT NOT NULL,
    display_order INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT fk_product_image_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CONSTRAINT uk_product_image_product_order UNIQUE (product_id, display_order),
    CONSTRAINT chk_product_image_display_order CHECK (display_order IN (1, 2)),
    CONSTRAINT chk_product_image_file_size CHECK (file_size > 0)
);

CREATE INDEX idx_product_image_product_id ON product_image (product_id);

