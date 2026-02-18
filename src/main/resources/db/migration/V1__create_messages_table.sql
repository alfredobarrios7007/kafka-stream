CREATE TABLE messages (
    id          CHAR(36)     NOT NULL,
    message     TEXT         NOT NULL,
    dt_received DATETIME(6)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
