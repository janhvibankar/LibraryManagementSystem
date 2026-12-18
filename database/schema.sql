-- Library Management System - MySQL 8.0 Database Schema
-- Reconstructed and verified against DAO queries in src/com/library/dao/

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- 1. Application Users (Authentication)
CREATE TABLE IF NOT EXISTS Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'ADMIN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Book Categories
CREATE TABLE IF NOT EXISTS Categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    status ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active'
) ENGINE=InnoDB;

-- 3. Authors
CREATE TABLE IF NOT EXISTS Authors (
    author_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    phone_number VARCHAR(30),
    INDEX idx_authors_name (name)
) ENGINE=InnoDB;

-- 4. Publishers
CREATE TABLE IF NOT EXISTS Publishers (
    publisher_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    address VARCHAR(255),
    phone_number VARCHAR(30)
) ENGINE=InnoDB;

-- 5. Books
CREATE TABLE IF NOT EXISTS Books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    book_name VARCHAR(255) NOT NULL,
    category_id INT NOT NULL,
    author_id INT NOT NULL,
    publisher_id INT NOT NULL,
    contents TEXT,
    no_of_pages INT NOT NULL,
    edition VARCHAR(50),
    isbn VARCHAR(50) NOT NULL UNIQUE,
    quantity INT NOT NULL,
    available_copies INT NOT NULL,
    INDEX idx_books_name (book_name),
    INDEX idx_books_category (category_id),
    INDEX idx_books_author (author_id),
    INDEX idx_books_publisher (publisher_id),
    CONSTRAINT fk_books_category
        FOREIGN KEY (category_id) REFERENCES Categories(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_books_author
        FOREIGN KEY (author_id) REFERENCES Authors(author_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_books_publisher
        FOREIGN KEY (publisher_id) REFERENCES Publishers(publisher_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_books_pages CHECK (no_of_pages > 0),
    CONSTRAINT chk_books_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_books_available CHECK (available_copies >= 0 AND available_copies <= quantity)
) ENGINE=InnoDB;

-- 6. Library Members
CREATE TABLE IF NOT EXISTS Members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    phone_number VARCHAR(30),
    email VARCHAR(150),
    INDEX idx_members_name (name)
) ENGINE=InnoDB;

-- 7. Borrowing Transactions
CREATE TABLE IF NOT EXISTS Borrowings (
    borrow_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NULL,
    INDEX idx_borrowings_member (member_id),
    INDEX idx_borrowings_book (book_id),
    INDEX idx_borrowings_return_date (return_date),
    CONSTRAINT fk_borrowings_book
        FOREIGN KEY (book_id) REFERENCES Books(book_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_borrowings_member
        FOREIGN KEY (member_id) REFERENCES Members(member_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_borrowings_dates CHECK (due_date >= borrow_date)
) ENGINE=InnoDB;
