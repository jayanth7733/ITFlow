-- Support Tickets Table
-- Run this SQL in your database to create the tickets table

CREATE TABLE IF NOT EXISTS support_tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    vendor_id INT NOT NULL,
    rental_id INT DEFAULT NULL,
    booking_id INT DEFAULT NULL,
    ticket_type ENUM('device', 'space') NOT NULL DEFAULT 'device',
    subject VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status ENUM('open', 'in_progress', 'resolved', 'closed') NOT NULL DEFAULT 'open',
    priority ENUM('low', 'medium', 'high', 'urgent') NOT NULL DEFAULT 'medium',
    vendor_response TEXT DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    FOREIGN KEY (rental_id) REFERENCES rentals(id) ON DELETE SET NULL,
    FOREIGN KEY (booking_id) REFERENCES space_bookings(id) ON DELETE SET NULL,
    INDEX idx_user (user_id),
    INDEX idx_vendor (vendor_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority)
);
