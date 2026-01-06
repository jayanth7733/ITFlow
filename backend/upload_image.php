<?php
/**
 * Upload Image/Document for Devices, Properties, or ID Proofs
 * Handles multipart form data upload
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

// Get upload type (device, property, id_proof, avatar)
$type = isset($_POST['type']) ? $_POST['type'] : 'device';
$id = isset($_POST['id']) ? intval($_POST['id']) : 0;

// Check if file was uploaded
if (!isset($_FILES['image']) || $_FILES['image']['error'] !== UPLOAD_ERR_OK) {
    echo json_encode([
        "success" => false,
        "message" => "No file uploaded or upload error"
    ]);
    exit();
}

$file = $_FILES['image'];

// Validate file type based on upload type
if ($type === 'id_proof') {
    // Allow images and PDFs for ID proof
    $allowedTypes = ['image/jpeg', 'image/png', 'image/jpg', 'image/webp', 'application/pdf'];
    $allowedMessage = "Invalid file type. Only JPG, PNG, WEBP, PDF are allowed";
} else {
    // Only images for devices/properties
    $allowedTypes = ['image/jpeg', 'image/png', 'image/jpg', 'image/webp'];
    $allowedMessage = "Invalid file type. Only JPG, PNG, WEBP are allowed";
}

// Detect actual MIME type using server-side sniffing
$finfo = new finfo(FILEINFO_MIME_TYPE);
$mimeType = $finfo->file($file['tmp_name']);

// If detection fails, fall back to uploaded type
if (!$mimeType) {
    $mimeType = $file['type'];
}

if (!in_array($mimeType, $allowedTypes)) {
    // Double check with client provided type as fallback if server is too strict/wrong
    // or if the client sent the correct type but server sniffed something else (unlikely for images)
    if (!in_array($file['type'], $allowedTypes)) {
         echo json_encode([
            "success" => false,
            "message" => $allowedMessage . " (Detected: " . $mimeType . ")"
        ]);
        exit();
    }
}

// Validate file size (max 5MB)
$maxSize = 5 * 1024 * 1024; // 5MB
if ($file['size'] > $maxSize) {
    echo json_encode([
        "success" => false,
        "message" => "File too large. Maximum 5MB allowed"
    ]);
    exit();
}

// Create uploads directory if not exists
$uploadDir = 'uploads/' . $type . 's/';
if (!is_dir($uploadDir)) {
    mkdir($uploadDir, 0755, true);
}

// Generate unique filename
$extension = pathinfo($file['name'], PATHINFO_EXTENSION);
$filename = $type . '_' . time() . '_' . uniqid() . '.' . $extension;
$filepath = $uploadDir . $filename;

// Move uploaded file
if (move_uploaded_file($file['tmp_name'], $filepath)) {
    // Generate full URL for the file
    $protocol = isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on' ? 'https' : 'http';
    $host = $_SERVER['HTTP_HOST'];
    $basePath = dirname($_SERVER['SCRIPT_NAME']);
    $fileUrl = $protocol . '://' . $host . $basePath . '/' . $filepath;
    
    // If ID provided, update the database record
    if ($id > 0) {
        if ($type === 'device') {
            $table = 'devices';
            $column = 'image_url';
        } else if ($type === 'property') {
            $table = 'rental_properties';
            $column = 'image_url';
        } else if ($type === 'id_proof') {
            $table = 'vendors';
            $column = 'id_proof_url';
        } else if ($type === 'avatar') {
            $table = 'users';
            $column = 'avatar_url';
        }
        
        if (isset($table) && isset($column)) {
            // Check if column exists, add if not
            $checkColumn = $conn->query("SHOW COLUMNS FROM $table LIKE '$column'");
            if ($checkColumn->num_rows == 0) {
                $conn->query("ALTER TABLE $table ADD COLUMN $column VARCHAR(500) DEFAULT NULL");
            }
            
            $updateQuery = "UPDATE $table SET $column = '$fileUrl' WHERE id = $id";
            $conn->query($updateQuery);
        }
    }
    
    echo json_encode([
        "success" => true,
        "message" => "File uploaded successfully",
        "image_url" => $fileUrl,
        "filename" => $filename
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to save uploaded file"
    ]);
}

$conn->close();
?>
