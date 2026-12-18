-- Library Management System - Sample Seed Data
-- Run after database/schema.sql

USE library_db;

-- Demo Admin User (local development seed only; PBKDF2-HMAC-SHA256 hash)
-- Username: admin
-- Initial demo password is documented in database/README.md; change it after first setup.
INSERT IGNORE INTO Users (username, password, role) VALUES
    ('admin', 'pbkdf2$65536$EsAUmLgA+NAqH5fhL2rtGA==$cUvsTgUYImWWaqDQkt+22UJZ4Miuo7m6TWVaXYKAHko=', 'ADMIN');

-- Categories
INSERT IGNORE INTO Categories (category_name, status) VALUES
    ('Computer Science', 'Active'),
    ('Literature & Fiction', 'Active'),
    ('Mathematics', 'Active'),
    ('History', 'Active'),
    ('Archive Reference', 'Inactive');

-- Authors
INSERT INTO Authors (name, address, phone_number)
SELECT 'Robert C. Martin', 'Chicago, IL, USA', '555-0101'
WHERE NOT EXISTS (SELECT 1 FROM Authors WHERE name = 'Robert C. Martin');

INSERT INTO Authors (name, address, phone_number)
SELECT 'Joshua Bloch', 'Pittsburgh, PA, USA', '555-0102'
WHERE NOT EXISTS (SELECT 1 FROM Authors WHERE name = 'Joshua Bloch');

INSERT INTO Authors (name, address, phone_number)
SELECT 'Martin Kleppmann', 'Cambridge, UK', '555-0103'
WHERE NOT EXISTS (SELECT 1 FROM Authors WHERE name = 'Martin Kleppmann');

INSERT INTO Authors (name, address, phone_number)
SELECT 'George Orwell', 'London, UK', '555-0104'
WHERE NOT EXISTS (SELECT 1 FROM Authors WHERE name = 'George Orwell');

-- Publishers
INSERT IGNORE INTO Publishers (name, address, phone_number) VALUES
    ('Prentice Hall', 'Upper Saddle River, NJ', '555-0201'),
    ('Addison-Wesley', 'Boston, MA', '555-0202'),
    ('OReilly Media', 'Sebastopol, CA', '555-0203'),
    ('Penguin Classics', 'London, UK', '555-0204');

-- Books (available_copies accounts for the 2 active sample loans below)
INSERT IGNORE INTO Books (book_name, category_id, author_id, publisher_id, contents, no_of_pages, edition, isbn, quantity, available_copies)
VALUES
    (
        'Clean Code',
        (SELECT category_id FROM Categories WHERE category_name = 'Computer Science'),
        (SELECT author_id FROM Authors WHERE name = 'Robert C. Martin' LIMIT 1),
        (SELECT publisher_id FROM Publishers WHERE name = 'Prentice Hall'),
        'Agile Software Craftsmanship',
        464,
        '1st',
        '978-0132350884',
        5,
        4
    ),
    (
        'Effective Java',
        (SELECT category_id FROM Categories WHERE category_name = 'Computer Science'),
        (SELECT author_id FROM Authors WHERE name = 'Joshua Bloch' LIMIT 1),
        (SELECT publisher_id FROM Publishers WHERE name = 'Addison-Wesley'),
        'Best Practices for the Java Platform',
        416,
        '3rd',
        '978-0134685991',
        4,
        3
    ),
    (
        'Designing Data-Intensive Applications',
        (SELECT category_id FROM Categories WHERE category_name = 'Computer Science'),
        (SELECT author_id FROM Authors WHERE name = 'Martin Kleppmann' LIMIT 1),
        (SELECT publisher_id FROM Publishers WHERE name = 'OReilly Media'),
        'Reliable, Scalable, and Maintainable Systems',
        616,
        '1st',
        '978-1449373320',
        3,
        3
    ),
    (
        '1984',
        (SELECT category_id FROM Categories WHERE category_name = 'Literature & Fiction'),
        (SELECT author_id FROM Authors WHERE name = 'George Orwell' LIMIT 1),
        (SELECT publisher_id FROM Publishers WHERE name = 'Penguin Classics'),
        'Dystopian Classic Novel',
        328,
        'Reprint',
        '978-0451524935',
        6,
        6
    );

-- Members
INSERT INTO Members (name, address, phone_number, email)
SELECT 'Aarav Sharma', '12 MG Road, Bengaluru', '9876543210', 'aarav.sharma@example.com'
WHERE NOT EXISTS (SELECT 1 FROM Members WHERE email = 'aarav.sharma@example.com');

INSERT INTO Members (name, address, phone_number, email)
SELECT 'Priya Nair', '45 Park Street, Kolkata', '9876543211', 'priya.nair@example.com'
WHERE NOT EXISTS (SELECT 1 FROM Members WHERE email = 'priya.nair@example.com');

INSERT INTO Members (name, address, phone_number, email)
SELECT 'Rohan Verma', '78 Civil Lines, Jaipur', '9876543212', 'rohan.verma@example.com'
WHERE NOT EXISTS (SELECT 1 FROM Members WHERE email = 'rohan.verma@example.com');

-- Borrowings (1 active non-overdue loan, 1 active overdue loan, 1 returned loan)
INSERT INTO Borrowings (book_id, member_id, borrow_date, due_date, return_date)
SELECT
    (SELECT book_id FROM Books WHERE isbn = '978-0132350884'),
    (SELECT member_id FROM Members WHERE email = 'aarav.sharma@example.com' LIMIT 1),
    DATE_SUB(CURDATE(), INTERVAL 3 DAY),
    DATE_ADD(CURDATE(), INTERVAL 11 DAY),
    NULL
WHERE NOT EXISTS (SELECT 1 FROM Borrowings);

INSERT INTO Borrowings (book_id, member_id, borrow_date, due_date, return_date)
SELECT
    (SELECT book_id FROM Books WHERE isbn = '978-0134685991'),
    (SELECT member_id FROM Members WHERE email = 'priya.nair@example.com' LIMIT 1),
    DATE_SUB(CURDATE(), INTERVAL 20 DAY),
    DATE_SUB(CURDATE(), INTERVAL 6 DAY),
    NULL
WHERE (SELECT COUNT(*) FROM Borrowings) = 1;

INSERT INTO Borrowings (book_id, member_id, borrow_date, due_date, return_date)
SELECT
    (SELECT book_id FROM Books WHERE isbn = '978-1449373320'),
    (SELECT member_id FROM Members WHERE email = 'rohan.verma@example.com' LIMIT 1),
    DATE_SUB(CURDATE(), INTERVAL 25 DAY),
    DATE_SUB(CURDATE(), INTERVAL 11 DAY),
    DATE_SUB(CURDATE(), INTERVAL 12 DAY)
WHERE (SELECT COUNT(*) FROM Borrowings) = 2;
