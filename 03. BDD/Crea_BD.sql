DROP DATABASE IF EXISTS api_paises;

CREATE DATABASE api_paises CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE api_paises;

CREATE TABLE pais(
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    capital VARCHAR(100),
    region VARCHAR(100) NOT NULL,
    poblacion BIGINT,
    moneda VARCHAR(100),
    UNIQUE KEY uk_pais_nombre (nombre)
);
