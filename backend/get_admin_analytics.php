<?php
/**
 * Get Admin Analytics - Platform-wide statistics
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

// 1. Total Revenue (all completed transactions)
$device_revenue_query = "SELECT COALESCE(SUM(total_amount), 0) as total FROM rentals WHERE status = 'completed'";
$device_revenue = $conn->query($device_revenue_query)->fetch_assoc()['total'];

$space_revenue_query = "SELECT COALESCE(SUM(total_amount), 0) as total FROM space_bookings WHERE status = 'completed'";
$space_revenue = $conn->query($space_revenue_query)->fetch_assoc()['total'];

$total_revenue = floatval($device_revenue) + floatval($space_revenue);

// 2. User Stats
$total_users_query = "SELECT COUNT(*) as count FROM users";
$total_users = $conn->query($total_users_query)->fetch_assoc()['count'];

// 3. Vendor Stats
$total_vendors_query = "SELECT COUNT(*) as count FROM vendors WHERE verification_status = 'verified'";
$total_vendors = $conn->query($total_vendors_query)->fetch_assoc()['count'];

$pending_vendors_query = "SELECT COUNT(*) as count FROM vendors WHERE verification_status = 'pending'";
$pending_vendors = $conn->query($pending_vendors_query)->fetch_assoc()['count'];

// 4. Total Devices & Spaces
$total_devices_query = "SELECT COUNT(*) as count FROM devices";
$total_devices = $conn->query($total_devices_query)->fetch_assoc()['count'];

$total_spaces_query = "SELECT COUNT(*) as count FROM rental_properties";
$total_spaces = $conn->query($total_spaces_query)->fetch_assoc()['count'];

// 5. Booking Stats
$total_rentals_query = "SELECT COUNT(*) as count FROM rentals";
$total_rentals = $conn->query($total_rentals_query)->fetch_assoc()['count'];

$active_rentals_query = "SELECT COUNT(*) as count FROM rentals WHERE status IN ('pending', 'active')";
$active_rentals = $conn->query($active_rentals_query)->fetch_assoc()['count'];

$total_space_bookings_query = "SELECT COUNT(*) as count FROM space_bookings";
$total_space_bookings = $conn->query($total_space_bookings_query)->fetch_assoc()['count'];

// 6. Revenue by Category
$category_revenue_query = "SELECT d.category, COALESCE(SUM(r.total_amount), 0) as revenue, COUNT(r.id) as count
    FROM devices d 
    LEFT JOIN rentals r ON d.id = r.device_id AND r.status = 'completed'
    GROUP BY d.category 
    ORDER BY revenue DESC 
    LIMIT 5";
$category_result = $conn->query($category_revenue_query);
$revenue_by_category = [];
while ($row = $category_result->fetch_assoc()) {
    $revenue_by_category[] = [
        "category" => $row['category'],
        "revenue" => floatval($row['revenue']),
        "count" => intval($row['count'])
    ];
}

// 7. Top Vendors by Revenue
$top_vendors_query = "SELECT v.id, v.company_name, v.rating, 
    COALESCE(SUM(r.total_amount), 0) as revenue,
    COUNT(r.id) as rental_count
    FROM vendors v 
    LEFT JOIN devices d ON v.id = d.vendor_id 
    LEFT JOIN rentals r ON d.id = r.device_id AND r.status = 'completed'
    WHERE v.verification_status = 'verified'
    GROUP BY v.id 
    ORDER BY revenue DESC 
    LIMIT 5";
$vendor_result = $conn->query($top_vendors_query);
$top_vendors = [];
while ($row = $vendor_result->fetch_assoc()) {
    $top_vendors[] = [
        "id" => intval($row['id']),
        "company_name" => $row['company_name'],
        "rating" => $row['rating'] ?? "0.0",
        "revenue" => floatval($row['revenue']),
        "rental_count" => intval($row['rental_count'])
    ];
}

// 8. Tender Stats
$total_tenders_query = "SELECT COUNT(*) as count FROM tenders";
$total_tenders = $conn->query($total_tenders_query)->fetch_assoc()['count'];

$open_tenders_query = "SELECT COUNT(*) as count FROM tenders WHERE status = 'open'";
$open_tenders = $conn->query($open_tenders_query)->fetch_assoc()['count'];

echo json_encode([
    "success" => true,
    "analytics" => [
        "total_revenue" => $total_revenue,
        "total_users" => intval($total_users),
        "total_vendors" => intval($total_vendors),
        "pending_vendors" => intval($pending_vendors),
        "total_devices" => intval($total_devices),
        "total_spaces" => intval($total_spaces),
        "total_rentals" => intval($total_rentals),
        "active_rentals" => intval($active_rentals),
        "total_space_bookings" => intval($total_space_bookings),
        "total_tenders" => intval($total_tenders),
        "open_tenders" => intval($open_tenders),
        "revenue_by_category" => $revenue_by_category,
        "top_vendors" => $top_vendors
    ]
]);

$conn->close();
?>
