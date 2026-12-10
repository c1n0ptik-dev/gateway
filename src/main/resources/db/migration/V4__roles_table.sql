CREATE TABLE roles (
    id SERIAL PRIMARY KEY, 
    role VARCHAR(50) UNIQUE NOT NULL
);

INSERT INTO roles (role) VALUES ('ADMIN'), ('USER');

CREATE TABLE users_roles (
    user_id BIGINT,
    role_id INT,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_role
    FOREIGN KEY (role_id) 
    REFERENCES roles(id) ON DELETE RESTRICT,
    CONSTRAINT fk_user
    FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE
);