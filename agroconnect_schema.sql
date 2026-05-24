-- =====================================================
-- AgroConnect POS — Esquema MySQL completo
-- Host: 127.0.0.1 | BD: agroconnect | User: root
-- Ejecutar: mysql -u root -p < agroconnect_schema.sql
-- =====================================================

CREATE DATABASE IF NOT EXISTS agroconnect
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE agroconnect;

-- ─── Administradores (tabla separada por seguridad) ──
CREATE TABLE IF NOT EXISTS admin_users (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(64)  NOT NULL,
  password   VARCHAR(255) NOT NULL COMMENT 'BCrypt hash en producción',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Cuentas de campesinos y distribuidores ──────────
CREATE TABLE IF NOT EXISTS accounts (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(64)  NOT NULL,
  password   VARCHAR(255) NOT NULL COMMENT 'BCrypt hash en producción',
  type       ENUM('farmer','distributor') NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  active     TINYINT(1) NOT NULL DEFAULT 1,
  location   VARCHAR(255) COMMENT 'Vereda/municipio — solo campesinos',
  phone      VARCHAR(32),
  UNIQUE KEY uq_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Productos agrícolas ──────────────────────────────
CREATE TABLE IF NOT EXISTS products (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(128)  NOT NULL,
  farmer     VARCHAR(64)   NOT NULL COMMENT 'username del campesino dueño',
  price      DECIMAL(14,2) NOT NULL,
  unit       VARCHAR(32)   NOT NULL DEFAULT 'kg',
  category   VARCHAR(64),
  image      VARCHAR(512),
  organic    TINYINT(1)   NOT NULL DEFAULT 0,
  stock      DECIMAL(14,2) NOT NULL DEFAULT 0,
  location   VARCHAR(255),
  phone      VARCHAR(32),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_farmer   (farmer),
  INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Pedidos ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS orders (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  order_number    VARCHAR(32)   NOT NULL,
  order_date      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal        DECIMAL(14,2) NOT NULL DEFAULT 0,
  tax             DECIMAL(14,2) NOT NULL DEFAULT 0,
  total           DECIMAL(14,2) NOT NULL DEFAULT 0,
  company_name    VARCHAR(128),
  contact_name    VARCHAR(128),
  email           VARCHAR(128),
  buyer_phone     VARCHAR(32),
  status          VARCHAR(32) NOT NULL DEFAULT 'pending',
  delivery_status VARCHAR(32) NOT NULL DEFAULT 'pending',
  UNIQUE KEY uq_order_number (order_number),
  INDEX idx_status   (status),
  INDEX idx_delivery (delivery_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Ítems de pedido ─────────────────────────────────
CREATE TABLE IF NOT EXISTS order_items (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  order_id   INT           NOT NULL,
  product_id INT           NOT NULL,
  name       VARCHAR(128),
  farmer     VARCHAR(64),
  location   VARCHAR(255),
  phone      VARCHAR(32),
  price      DECIMAL(14,2),
  unit       VARCHAR(32),
  quantity   DECIMAL(14,2),
  image      VARCHAR(512),
  FOREIGN KEY fk_oi_order (order_id)
    REFERENCES orders(id) ON DELETE CASCADE,
  INDEX idx_order_id  (order_id),
  INDEX idx_farmer_oi (farmer)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Datos de demostración ────────────────────────────
-- Admin (contraseña: admin123)
INSERT IGNORE INTO admin_users (username, password)
VALUES ('admin', 'admin123');

-- Cuentas de prueba
INSERT IGNORE INTO accounts
  (username, password, type, active, location, phone)
VALUES
  ('demo_farmer',      '1234', 'farmer',      1,
   'Vereda El Ejemplo, Zipaquirá', '+57 300 123 4567'),
  ('demo_distributor', '1234', 'distributor', 1, NULL, NULL);

-- Productos de prueba
INSERT IGNORE INTO products
  (name, farmer, price, unit, category, image, organic, stock, location, phone)
VALUES
  ('Tomates Cherry Orgánicos','demo_farmer',15000,'kg','Verduras',
   'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=400',1,50,
   'Vereda La Pradera, Cajicá','+57 310 234 5678'),
  ('Aguacates Hass','demo_farmer',8500,'kg','Frutas',
   'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=400',1,30,
   'Vereda El Hato, Subachoque','+57 315 876 5432'),
  ('Lechugas Hidropónicas','demo_farmer',3500,'unidad','Hortalizas',
   'https://images.unsplash.com/photo-1622206151226-18ca2c9ab4a1?w=400',0,100,
   'Vereda Cerca de Piedra, Chía','+57 320 456 7890'),
  ('Fresas Frescas','demo_farmer',12000,'kg','Frutas',
   'https://images.unsplash.com/photo-1518635017498-87f514b751ba?w=400',1,25,
   'Vereda San Antonio, Tenjo','+57 311 987 6543'),
  ('Zanahorias Orgánicas','demo_farmer',4500,'kg','Verduras',
   'https://images.unsplash.com/photo-1598170845058-32b9d6a5da37?w=400',1,60,
   'Vereda El Mortiño, Tabio','+57 318 234 5678'),
  ('Cilantro Fresco','demo_farmer',2000,'unidad','Hierbas Aromáticas',
   'https://images.unsplash.com/photo-1618375569909-3c8616cf7733?w=400',1,80,
   'Vereda Río Grande, Sopó','+57 312 654 3210');
