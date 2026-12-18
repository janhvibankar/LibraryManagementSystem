-- Optional Dedicated MySQL User Setup Script
-- Replace 'CHANGE_ME_STRONG_PASSWORD' before executing as a MySQL administrator.

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'library_user'@'localhost' IDENTIFIED BY 'CHANGE_ME_STRONG_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_user'@'localhost';
FLUSH PRIVILEGES;
