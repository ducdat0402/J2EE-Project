CREATE TABLE markets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    category_id BIGINT,
    creator_id BIGINT NOT NULL,
    close_time DATETIME NOT NULL,
    status ENUM('OPEN','CLOSED','RESOLVED') DEFAULT 'OPEN',
    resolved_outcome_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (creator_id) REFERENCES users(id)
);

CREATE TABLE outcomes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    market_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    total_staked DECIMAL(15,2) DEFAULT 0.00,
    FOREIGN KEY (market_id) REFERENCES markets(id)
);

ALTER TABLE markets ADD CONSTRAINT fk_markets_resolved_outcome
    FOREIGN KEY (resolved_outcome_id) REFERENCES outcomes(id);
