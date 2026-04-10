CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;


CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)                    NOT NULL,
    email       VARCHAR(100)                    NOT NULL UNIQUE,
    password    VARCHAR(255)                    NOT NULL,
    role        ENUM('admin', 'member')         DEFAULT 'member',
    created_at  TIMESTAMP                       DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS books (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200)    NOT NULL,
    author      VARCHAR(100)    NOT NULL,
    isbn        VARCHAR(20)     NOT NULL UNIQUE,
    quantity    INT             NOT NULL DEFAULT 1,
    available   INT             NOT NULL DEFAULT 1,
    created_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS transactions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT             NOT NULL,
    book_id     INT             NOT NULL,
    issue_date  DATE            NOT NULL,
    due_date    DATE            NOT NULL,
    return_date DATE,
    fine        DECIMAL(10, 2)  DEFAULT 0.00,
    status      ENUM('issued', 'returned') DEFAULT 'issued',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);


INSERT INTO users (name, email, password, role)
VALUES ('Admin', 'admin@library.com', 'admin123', 'admin');

INSERT INTO books (title, author, isbn, quantity, available) VALUES
('Clean Code',                   'Robert C. Martin',  '978-0132350884', 3, 3),
('Introduction to Algorithms',   'Cormen et al.',     '978-0262033848', 2, 2),
('Head First Java',              'Kathy Sierra',      '978-0596009205', 4, 4),
('The Pragmatic Programmer',     'Hunt & Thomas',     '978-0135957059', 2, 2),
('Database System Concepts',     'Silberschatz',      '978-0078022159', 3, 3);
