-- Pending Registrations Table for OTP Verification
-- Run this SQL to create the table

CREATE TABLE IF NOT EXISTS pending_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    otp_code VARCHAR(6) NOT NULL,
    user_type ENUM('user', 'vendor') NOT NULL,
    registration_data JSON NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME DEFAULT NULL,
    is_verified TINYINT(1) DEFAULT 0,
    INDEX idx_email (email),
    INDEX idx_otp (otp_code),
    INDEX idx_expires (expires_at)
);

-- Clean up expired records (run periodically or via cron)
-- DELETE FROM pending_registrations WHERE expires_at < NOW();
