-- Chat Messages Table
-- Run this SQL in your database to create the chat messages table

CREATE TABLE IF NOT EXISTS chat_messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_type ENUM('user', 'vendor') NOT NULL,
    sender_id INT NOT NULL,
    receiver_type ENUM('user', 'vendor') NOT NULL,
    receiver_id INT NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sender (sender_type, sender_id),
    INDEX idx_receiver (receiver_type, receiver_id),
    INDEX idx_conversation (sender_type, sender_id, receiver_type, receiver_id)
);
