-- =====================================================
-- F1 Merchandise E-Commerce Database
-- Version: 3.0 (Native Java)
-- Generated: 2025-12-15
-- =====================================================
-- Features Supported:
-- 1. User Authentication (Bearer Token)
-- 2. Product Catalog with Team Association
-- 3. Shopping Cart
-- 4. Orders & Checkout
-- 5. Payment Management
-- 6. Admin Dashboard & Reports
-- =====================================================

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

-- =====================================================
-- DATABASE
-- =====================================================
DROP DATABASE IF EXISTS `f1_merchandise`;
CREATE DATABASE `f1_merchandise` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `f1_merchandise`;

-- =====================================================
-- CORE APPLICATION TABLES
-- =====================================================

-- Users Table
CREATE TABLE `users` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `role` ENUM('admin', 'customer') NOT NULL DEFAULT 'customer',
    `phone` VARCHAR(20) DEFAULT NULL,
    `address` TEXT DEFAULT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `users_email_unique` (`email`),
    KEY `users_role_index` (`role`),
    KEY `users_is_active_index` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- API Tokens Table (Bearer Token Authentication)
CREATE TABLE `api_tokens` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `token` VARCHAR(255) NOT NULL,
    `expires_at` TIMESTAMP NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `api_tokens_token_unique` (`token`),
    KEY `api_tokens_user_id_foreign` (`user_id`),
    KEY `api_tokens_expires_at_index` (`expires_at`),
    CONSTRAINT `api_tokens_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Teams Table (F1 Teams)
CREATE TABLE `teams` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL,
    `color` VARCHAR(7) NOT NULL COMMENT 'Hex color code',
    `logo` VARCHAR(255) DEFAULT NULL,
    `description` TEXT DEFAULT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `teams_slug_unique` (`slug`),
    KEY `teams_is_active_index` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Product Categories Table
CREATE TABLE `categories` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL,
    `description` TEXT DEFAULT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `categories_slug_unique` (`slug`),
    KEY `categories_is_active_index` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Products Table
CREATE TABLE `products` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `team_id` BIGINT UNSIGNED DEFAULT NULL,
    `category_id` BIGINT UNSIGNED DEFAULT NULL,
    `name` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL,
    `description` TEXT DEFAULT NULL,
    `price` DECIMAL(12,2) NOT NULL,
    `stock` INT UNSIGNED NOT NULL DEFAULT 0,
    `image` VARCHAR(255) DEFAULT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `products_slug_unique` (`slug`),
    KEY `products_team_id_foreign` (`team_id`),
    KEY `products_category_id_foreign` (`category_id`),
    KEY `products_is_active_index` (`is_active`),
    KEY `products_price_index` (`price`),
    CONSTRAINT `products_team_id_foreign` FOREIGN KEY (`team_id`) REFERENCES `teams` (`id`) ON DELETE SET NULL,
    CONSTRAINT `products_category_id_foreign` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Cart Items Table
CREATE TABLE `cart_items` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `product_id` BIGINT UNSIGNED NOT NULL,
    `quantity` INT UNSIGNED NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `cart_items_user_product_unique` (`user_id`, `product_id`),
    KEY `cart_items_product_id_foreign` (`product_id`),
    CONSTRAINT `cart_items_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `cart_items_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Orders Table
CREATE TABLE `orders` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `order_number` VARCHAR(50) NOT NULL,
    `status` ENUM('pending', 'approved', 'processing', 'shipped', 'delivered', 'cancelled') NOT NULL DEFAULT 'pending',
    `total_amount` DECIMAL(12,2) NOT NULL,
    `shipping_address` TEXT NOT NULL,
    `shipping_phone` VARCHAR(20) NOT NULL,
    `notes` TEXT DEFAULT NULL,
    `approved_at` TIMESTAMP NULL DEFAULT NULL,
    `approved_by` BIGINT UNSIGNED DEFAULT NULL,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `orders_order_number_unique` (`order_number`),
    KEY `orders_user_id_foreign` (`user_id`),
    KEY `orders_status_index` (`status`),
    KEY `orders_approved_by_foreign` (`approved_by`),
    CONSTRAINT `orders_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `orders_approved_by_foreign` FOREIGN KEY (`approved_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Order Items Table
CREATE TABLE `order_items` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT UNSIGNED NOT NULL,
    `product_id` BIGINT UNSIGNED NOT NULL,
    `product_name` VARCHAR(255) NOT NULL COMMENT 'Snapshot of product name at order time',
    `product_price` DECIMAL(12,2) NOT NULL COMMENT 'Snapshot of product price at order time',
    `quantity` INT UNSIGNED NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `order_items_order_id_foreign` (`order_id`),
    KEY `order_items_product_id_foreign` (`product_id`),
    CONSTRAINT `order_items_order_id_foreign` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `order_items_product_id_foreign` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Payments Table
CREATE TABLE `payments` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT UNSIGNED NOT NULL,
    `payment_method` ENUM('bank_transfer', 'e_wallet', 'cod') NOT NULL,
    `amount` DECIMAL(12,2) NOT NULL,
    `status` ENUM('pending', 'paid', 'failed', 'refunded') NOT NULL DEFAULT 'pending',
    `payment_proof` VARCHAR(255) DEFAULT NULL COMMENT 'Path to payment proof image',
    `paid_at` TIMESTAMP NULL DEFAULT NULL,
    `verified_at` TIMESTAMP NULL DEFAULT NULL,
    `verified_by` BIGINT UNSIGNED DEFAULT NULL,
    `created_at` TIMESTAMP NULL DEFAULT NULL,
    `updated_at` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `payments_order_id_foreign` (`order_id`),
    KEY `payments_status_index` (`status`),
    KEY `payments_verified_by_foreign` (`verified_by`),
    CONSTRAINT `payments_order_id_foreign` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `payments_verified_by_foreign` FOREIGN KEY (`verified_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- SEED DATA
-- =====================================================

-- Insert Admin User (password: password)
INSERT INTO `users` (`id`, `name`, `email`, `password`, `role`, `phone`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Administrator', 'admin@f1store.com', '$2a$12$sDRg01owD/NP6DbrT79Uxuw7TMWyMP/MbUIE.CA2RjvGeAn7lQXga', 'admin', '081234567890', TRUE, NOW(), NOW());

-- Insert Customer Users (password: password)
INSERT INTO `users` (`id`, `name`, `email`, `password`, `role`, `phone`, `address`, `is_active`, `created_at`, `updated_at`) VALUES
(2, 'John Doe', 'john@example.com', '$2a$12$sDRg01owD/NP6DbrT79Uxuw7TMWyMP/MbUIE.CA2RjvGeAn7lQXga', 'customer', '081111111111', 'Jl. Sudirman No. 1, Jakarta', TRUE, NOW(), NOW()),
(3, 'Jane Smith', 'jane@example.com', '$2a$12$sDRg01owD/NP6DbrT79Uxuw7TMWyMP/MbUIE.CA2RjvGeAn7lQXga', 'customer', '082222222222', 'Jl. Thamrin No. 2, Jakarta', TRUE, NOW(), NOW());

-- Insert F1 Teams
INSERT INTO `teams` (`id`, `name`, `slug`, `color`, `logo`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Ferrari', 'ferrari', '#DC0000', 'teams/ferrari.png', 'Scuderia Ferrari - The most successful team in F1 history', TRUE, NOW(), NOW()),
(2, 'Red Bull Racing', 'red-bull-racing', '#1E41FF', 'teams/redbull.png', 'Oracle Red Bull Racing - Dominant force in modern F1', TRUE, NOW(), NOW()),
(3, 'Mercedes', 'mercedes', '#00D2BE', 'teams/mercedes.png', 'Mercedes-AMG Petronas F1 Team', TRUE, NOW(), NOW()),
(4, 'McLaren', 'mclaren', '#FF8700', 'teams/mclaren.png', 'McLaren F1 Team - British racing legends', TRUE, NOW(), NOW()),
(5, 'Aston Martin', 'aston-martin', '#006F62', 'teams/astonmartin.png', 'Aston Martin Aramco F1 Team', TRUE, NOW(), NOW()),
(6, 'Alpine', 'alpine', '#0090FF', 'teams/alpine.png', 'BWT Alpine F1 Team', TRUE, NOW(), NOW()),
(7, 'Williams', 'williams', '#005AFF', 'teams/williams.png', 'Williams Racing', TRUE, NOW(), NOW()),
(8, 'Haas', 'haas', '#FFFFFF', 'teams/haas.png', 'MoneyGram Haas F1 Team', TRUE, NOW(), NOW()),
(9, 'Kick Sauber', 'kick-sauber', '#52E252', 'teams/sauber.png', 'Stake F1 Team Kick Sauber', TRUE, NOW(), NOW()),
(10, 'Racing Bulls', 'racing-bulls', '#2B4562', 'teams/racingbulls.png', 'Visa Cash App RB F1 Team', TRUE, NOW(), NOW());

-- Insert Categories
INSERT INTO `categories` (`id`, `name`, `slug`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Apparel', 'apparel', 'Team wear, t-shirts, polos, and clothing', TRUE, NOW(), NOW()),
(2, 'Caps & Headwear', 'caps-headwear', 'Team caps, driver caps, hats, and beanies', TRUE, NOW(), NOW()),
(3, 'Accessories', 'accessories', 'Bags, keychains, water bottles, and other accessories', TRUE, NOW(), NOW()),
(4, 'Collectibles', 'collectibles', 'Die-cast models, signed memorabilia', TRUE, NOW(), NOW()),
(5, 'Outerwear', 'outerwear', 'Jackets, hoodies, and sweaters', TRUE, NOW(), NOW());

-- Insert Products (using real image filenames from folder)
INSERT INTO `products` (`id`, `team_id`, `category_id`, `name`, `slug`, `description`, `price`, `stock`, `image`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 1, 2, 'Ferrari Monza GP Cap', 'ferrari-monza-gp-cap', 'Official Scuderia Ferrari Monza GP Cap', 750000.00, 30, 'FerrariMonzaCap.jpg', TRUE, NOW(), NOW()),
(2, 1, 1, 'Ferrari Team Polo', 'ferrari-team-polo', 'Official Scuderia Ferrari 2025 Team Polo', 1200000.00, 25, 'FerrariPolo.webp', TRUE, NOW(), NOW()),
(3, 1, 5, 'Ferrari Team Racing Jacket', 'ferrari-team-racing-jacket', 'Official Ferrari Team Racing Jacket', 2500000.00, 15, 'FerrariTeamRacingJacket.jpg', TRUE, NOW(), NOW()),
(4, 2, 1, 'Red Bull Racing 2025 Team Polo', 'redbull-2025-team-polo', 'Official Oracle Red Bull Racing team polo shirt', 1200000.00, 25, 'Redbull2025TeamPolo.webp', TRUE, NOW(), NOW()),
(5, 2, 5, 'Red Bull Racing Logo Hoodie', 'redbull-logo-hoodie', 'Official Red Bull Racing Logo Hoodie', 1800000.00, 20, 'RedBullRacingLogoHoodie.jpg', TRUE, NOW(), NOW()),
(6, 2, 2, 'Max Verstappen Driver Cap', 'max-verstappen-cap-2025', 'Official Max Verstappen driver cap', 750000.00, 40, 'topimax.jpg', TRUE, NOW(), NOW()),
(7, 3, 5, 'Mercedes Team Hoodie', 'mercedes-team-hoodie', 'Official Mercedes-AMG Petronas F1 Team hoodie', 1800000.00, 20, 'adidas2025TeamHoodie.webp', TRUE, NOW(), NOW()),
(8, 3, 1, 'Mercedes Team Polo', 'mercedes-team-polo', 'Official Mercedes-AMG Petronas F1 Team polo', 1200000.00, 25, 'adidas2025TeamPolo.webp', TRUE, NOW(), NOW()),
(9, 4, 5, 'McLaren Team Hoodie', 'mclaren-team-hoodie', 'Official McLaren F1 Team Hoodie', 1800000.00, 20, 'hodiee_mclaren.jpg', TRUE, NOW(), NOW()),
(10, 4, 2, 'McLaren Team Cap', 'mclaren-team-cap', 'Official McLaren F1 Team Cap', 650000.00, 35, 'cap_mclaren.jpg', TRUE, NOW(), NOW()),
(11, 5, 5, 'Aston Martin 2025 Team Hoodie', 'astonmartin-2025-hoodie', 'Official Aston Martin F1 Team Hoodie', 1700000.00, 18, 'AstonMartin2025TeamHoodie.webp', TRUE, NOW(), NOW()),
(12, 5, 1, 'Aston Martin 2025 Team Polo', 'astonmartin-2025-polo', 'Official Aston Martin F1 Team Polo', 1100000.00, 22, 'AstonMartin2025TeamPolo.webp', TRUE, NOW(), NOW()),
(13, 6, 5, 'Alpine 2025 Team Hoodie', 'alpine-2025-hoodie', 'Official BWT Alpine F1 Team Hoodie', 1600000.00, 20, 'Alpine2025TeamHoodie.jpg', TRUE, NOW(), NOW()),
(14, 7, 5, 'Williams 2025 Team Hybrid Jacket', 'williams-2025-jacket', 'Official Williams Racing Hybrid Jacket', 2200000.00, 15, 'Williams2025TeamHybridJacket.webp', TRUE, NOW(), NOW()),
(15, 7, 1, 'Williams 2025 Team Polo', 'williams-2025-polo', 'Official Williams Racing Team Polo', 1100000.00, 25, 'Williams2025TeamPolo.webp', TRUE, NOW(), NOW()),
(16, 8, 1, 'Haas 2025 Team Polo', 'haas-2025-polo', 'Official MoneyGram Haas F1 Team Polo', 950000.00, 20, 'Haas2025TeamPolo.webp', TRUE, NOW(), NOW()),
(17, 9, 2, 'Kick Sauber Bucket Hat', 'kicksauber-bucket-hat', 'Official Kick Sauber F1 Team Bucket Hat', 550000.00, 30, 'KSbuckethat.webp', TRUE, NOW(), NOW()),
(18, 10, 2, 'Racing Bulls Team Cap', 'racingbulls-team-cap', 'Official Visa Cash App RB Team Cap', 600000.00, 28, 'racingbullsneweraHat.jpg', TRUE, NOW(), NOW()),
(19, 1, 2, 'Charles Leclerc Driver Cap', 'charles-leclerc-driver-cap', 'Official Charles Leclerc Driver Cap', 750000.00, 35, 'CharlesLeclercDriverCap.webp', TRUE, NOW(), NOW()),
(20, 2, 5, 'Red Bull Racing 2025 Zip Hoodie', 'redbull-2025-zip-hoodie', 'Official Red Bull Racing Team Zip Hoodie', 1900000.00, 15, 'Redbull2025TeamZipHoodie.webp', TRUE, NOW(), NOW());

-- Insert Sample Cart Items
INSERT INTO `cart_items` (`id`, `user_id`, `product_id`, `quantity`, `created_at`, `updated_at`) VALUES
(1, 2, 1, 2, NOW(), NOW()),
(2, 2, 6, 1, NOW(), NOW());

-- Insert Sample Orders
INSERT INTO `orders` (`id`, `user_id`, `order_number`, `status`, `total_amount`, `shipping_address`, `shipping_phone`, `notes`, `approved_at`, `approved_by`, `created_at`, `updated_at`) VALUES
(1, 2, 'ORD-20251214-0001', 'delivered', 2250000.00, 'Jl. Sudirman No. 1, Jakarta 10220', '081111111111', 'Tolong packing dengan bubble wrap', NOW(), 1, NOW(), NOW()),
(2, 3, 'ORD-20251214-0002', 'pending', 1800000.00, 'Jl. Thamrin No. 2, Jakarta 10110', '082222222222', NULL, NULL, NULL, NOW(), NOW());

-- Insert Sample Order Items
INSERT INTO `order_items` (`id`, `order_id`, `product_id`, `product_name`, `product_price`, `quantity`, `subtotal`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'Ferrari Monza GP Cap', 750000.00, 2, 1500000.00, NOW(), NOW()),
(2, 1, 6, 'Max Verstappen Driver Cap', 750000.00, 1, 750000.00, NOW(), NOW()),
(3, 2, 9, 'McLaren Team Hoodie', 1800000.00, 1, 1800000.00, NOW(), NOW());

-- Insert Sample Payments
INSERT INTO `payments` (`id`, `order_id`, `payment_method`, `amount`, `status`, `paid_at`, `verified_at`, `verified_by`, `created_at`, `updated_at`) VALUES
(1, 1, 'bank_transfer', 2250000.00, 'paid', NOW(), NOW(), 1, NOW(), NOW()),
(2, 2, 'e_wallet', 1800000.00, 'pending', NULL, NULL, NULL, NOW(), NOW());

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
