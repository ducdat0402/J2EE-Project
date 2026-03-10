CREATE TABLE bets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    market_id BIGINT NOT NULL,
    outcome_id BIGINT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    payout DECIMAL(15,2),
    status ENUM('PENDING','WON','LOST') DEFAULT 'PENDING',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (market_id) REFERENCES markets(id),
    FOREIGN KEY (outcome_id) REFERENCES outcomes(id)
);
