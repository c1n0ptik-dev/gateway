CREATE TABLE users (
    id BIGINT PRIMARY KEY, 
    email VARCHAR(100) NOT NULL UNIQUE,
    hashed_password VARCHAR(1000) NOT NUll 
);