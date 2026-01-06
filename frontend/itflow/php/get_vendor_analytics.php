<?php
/**
 * Get Vendor Analytics - Dynamic stats for vendor dashboard
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID is required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);

// 1. Total Revenue from Device Rentals (completed)
$rental_revenue_query = "SELECT COALESCE(SUM(r.total_amount), 0) as total 
    FROM rentals r 
    JOIN devices d ON r.device_id = d.id 
    WHERE d.vendor_id = $vendor_id AND r.status = 'completed'";
$rental_revenue = $conn->query($rental_revenue_query)->fetch_assoc()['total'];

// 2. Total Revenue from Space Bookings (completed)
$space_revenue_query = "SELECT COALESCE(SUM(sb.total_amount), 0) as total 
    FROM space_bookings sb 
    JOIN rental_properties rp ON sb.property_id = rp.id 
    WHERE rp.vendor_id = $vendor_id AND sb.status = 'completed'";
$space_revenue = $conn->query($space_revenue_query)->fetch_assoc()['total'];

$total_revenue = floatval($rental_revenue) + floatval($space_revenue);

// 3. Total Bookings Count (devices + spaces)
$device_bookings_query = "SELECT COUNT(*) as count 
    FROM rentals r 
    JOIN devices d ON r.device_id = d.id 
    WHERE d.vendor_id = $vendor_id";
$device_bookings = $conn->query($device_bookings_query)->fetch_assoc()['count'];

$space_bookings_query = "SELECT COUNT(*) as count 
    FROM space_bookings sb 
    JOIN rental_properties rp ON sb.property_id = rp.id 
    WHERE rp.vendor_id = $vendor_id";
$space_bookings = $conn->query($space_bookings_query)->fetch_assoc()['count'];

$total_bookings = intval($device_bookings) + intval($space_bookings);

// 4. Active Bookings (pending + active)
$active_device_query = "SELECT COUNT(*) as count 
    FROM rentals r 
    JOIN devices d ON r.device_id = d.id 
    WHERE d.vendor_id = $vendor_id AND r.status IN ('pending', 'active')";
$active_device = $conn->query($active_device_query)->fetch_assoc()['count'];

$active_space_query = "SELECT COUNT(*) as count 
    FROM space_bookings sb 
    JOIN rental_properties rp ON sb.property_id = rp.id 
    WHERE rp.vendor_id = $vendor_id AND sb.status IN ('pending', 'confirmed')";
$active_space = $conn->query($active_space_query)->fetch_assoc()['count'];

$active_bookings = intval($active_device) + intval($active_space);

// 5. Device Stats
$device_total_query = "SELECT COUNT(*) as count FROM devices WHERE vendor_id = $vendor_id";
$device_total = $conn->query($device_total_query)->fetch_assoc()['count'];

$device_available_query = "SELECT COUNT(*) as count FROM devices WHERE vendor_id = $vendor_id AND status = 'available'";
$device_available = $conn->query($device_available_query)->fetch_assoc()['count'];

// 6. Space Stats
$space_total_query = "SELECT COUNT(*) as count FROM rental_properties WHERE vendor_id = $vendor_id";
$space_total = $conn->query($space_total_query)->fetch_assoc()['count'];

$space_available_query = "SELECT COUNT(*) as count FROM rental_properties WHERE vendor_id = $vendor_id AND status = 'available'";
$space_available = $conn->query($space_available_query)->fetch_assoc()['count'];

// 7. Top Devices by Rental Count
$top_devices_query = "SELECT d.name, d.category, COUNT(r.id) as rental_count, 
    COALESCE(SUM(r.total_amount), 0) as revenue
    FROM devices d 
    LEFT JOIN rentals r ON d.id = r.device_id 
    WHERE d.vendor_id = $vendor_id 
    GROUP BY d.id 
    ORDER BY rental_count DESC 
    LIMIT 5";
$top_devices_result = $conn->query($top_devices_query);
$top_devices = [];
while ($row = $top_devices_result->fetch_assoc()) {
    $top_devices[] = [
        "name" => $row['name'],
        "category" => $row['category'],
        "rental_count" => intval($row['rental_count']),
        "revenue" => floatval($row['revenue'])
    ];
}

// 8. Vendor Rating
$rating_query = "SELECT rating FROM vendors WHERE id = $vendor_id";
$rating = $conn->query($rating_query)->fetch_assoc()['rating'] ?? "0.0";

echo json_encode([
    "success" => true,
    "analytics" => [
        "total_revenue" => $total_revenue,
        "total_bookings" => $total_bookings,
        "active_bookings" => $active_bookings,
        "device_count" => intval($device_total),
        "device_available" => intval($device_available),
        "space_count" => intval($space_total),
        "space_available" => intval($space_available),
        "rating" => $rating,
        "top_devices" => $top_devices
    ]
]);

$conn->close();
?>
