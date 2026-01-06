<?php
/**
 * Forgot Password - Send OTP via Email
 * Generates OTP and sends to user's registered email
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';
include_once 'mail_config.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->contact) || empty($data->role)) {
    echo json_encode(["success" => false, "message" => "Email and role are required"]);
    exit();
}

$contact = $conn->real_escape_string($data->contact);
$role = $conn->real_escape_string($data->role);

// Determine table based on role
$table = '';
$emailField = 'email';
$idField = 'id';

if ($role === 'user' || $role === 'User') {
    $table = 'users';
} elseif ($role === 'vendor' || $role === 'Vendor') {
    $table = 'vendors';
} elseif ($role === 'admin' || $role === 'Admin') {
    $table = 'admins';
} else {
    echo json_encode(["success" => false, "message" => "Invalid role"]);
    exit();
}

// Check if email exists
$query = "SELECT $idField, $emailField FROM $table WHERE $emailField = '$contact'";
$result = $conn->query($query);

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "No account found with this email"]);
    exit();
}

$user = $result->fetch_assoc();
$email = $user[$emailField];

// Generate OTP
$otp = generateOTP();
$expiresAt = date('Y-m-d H:i:s', strtotime('+' . OTP_EXPIRY_MINUTES . ' minutes'));

// Delete any existing password reset OTP for this email
$conn->query("DELETE FROM password_reset_otps WHERE email = '$email'");

// Create password_reset_otps table if not exists
$conn->query("CREATE TABLE IF NOT EXISTS password_reset_otps (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    otp_code VARCHAR(6) NOT NULL,
    role VARCHAR(50) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME DEFAULT NULL,
    is_verified TINYINT(1) DEFAULT 0,
    INDEX idx_email (email),
    INDEX idx_otp (otp_code)
)");

// Insert new OTP
$stmt = $conn->prepare("INSERT INTO password_reset_otps (email, otp_code, role, expires_at) VALUES (?, ?, ?, ?)");
$stmt->bind_param("ssss", $email, $otp, $role, $expiresAt);

if (!$stmt->execute()) {
    echo json_encode(["success" => false, "message" => "Failed to generate OTP"]);
    exit();
}

// Send OTP email
$subject = "ITFlow - Password Reset Code";
$body = getPasswordResetEmailTemplate($otp);
$emailResult = sendEmail($email, $subject, $body);

if ($emailResult['success']) {
    echo json_encode([
        "success" => true, 
        "message" => "OTP sent to your email",
        "email" => $email
    ]);
} else {
    echo json_encode([
        "success" => true, 
        "message" => "OTP generated. Check your email.",
        "email" => $email,
        "debug" => $emailResult['message']
    ]);
}

$stmt->close();
$conn->close();

/**
 * Get Password Reset email HTML template
 */
function getPasswordResetEmailTemplate($otp) {
    return "
    <!DOCTYPE html>
    <html>
    <head>
        <meta charset='UTF-8'>
        <meta name='viewport' content='width=device-width, initial-scale=1.0'>
    </head>
    <body style='margin: 0; padding: 0; font-family: Arial, sans-serif; background-color: #f7f9fc;'>
        <table width='100%' cellpadding='0' cellspacing='0' style='max-width: 600px; margin: 0 auto; background-color: #ffffff;'>
            <tr>
                <td style='padding: 40px 30px; text-align: center; background: linear-gradient(135deg, #2563EB 0%, #1d4ed8 100%);'>
                    <h1 style='color: #ffffff; margin: 0; font-size: 28px;'>ITFlow</h1>
                    <p style='color: rgba(255,255,255,0.9); margin: 10px 0 0 0;'>Password Reset</p>
                </td>
            </tr>
            <tr>
                <td style='padding: 40px 30px;'>
                    <h2 style='color: #1f2937; margin: 0 0 20px 0;'>Reset Your Password</h2>
                    <p style='color: #4b5563; font-size: 16px; line-height: 1.6;'>
                        We received a request to reset your password. Use the following OTP code to proceed:
                    </p>
                    
                    <div style='background-color: #f3f4f6; border-radius: 12px; padding: 30px; text-align: center; margin: 30px 0;'>
                        <span style='font-size: 36px; font-weight: bold; letter-spacing: 8px; color: #2563EB;'>{$otp}</span>
                    </div>
                    
                    <p style='color: #6b7280; font-size: 14px;'>
                        This code will expire in <strong>" . OTP_EXPIRY_MINUTES . " minutes</strong>.
                    </p>
                    <p style='color: #6b7280; font-size: 14px;'>
                        If you didn't request a password reset, please ignore this email or contact support.
                    </p>
                </td>
            </tr>
            <tr>
                <td style='padding: 30px; background-color: #f9fafb; text-align: center;'>
                    <p style='color: #9ca3af; font-size: 12px; margin: 0;'>
                        &copy; 2026 ITFlow. All rights reserved.
                    </p>
                </td>
            </tr>
        </table>
    </body>
    </html>
    ";
}
?>
