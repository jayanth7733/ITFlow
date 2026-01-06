<?php
/**
 * Get AI Recommendations
 * Returns recommended devices based on user's rental history and popular items
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

$user_id = isset($data->user_id) ? intval($data->user_id) : 0;

$recommendations = [];

// Strategy 1: Get categories user has rented before and suggest similar
if ($user_id > 0) {
    $userCatsQuery = "SELECT DISTINCT d.category 
                      FROM rentals r
                      JOIN devices d ON r.device_id = d.id
                      WHERE r.user_id = $user_id
                      LIMIT 3";
    $userCatsResult = $conn->query($userCatsQuery);
    
    $userCategories = [];
    if ($userCatsResult && $userCatsResult->num_rows > 0) {
        while ($row = $userCatsResult->fetch_assoc()) {
            $userCategories[] = "'" . $conn->real_escape_string($row['category']) . "'";
        }
    }
    
    // Recommend devices from same categories that user hasn't rented
    if (!empty($userCategories)) {
        $catList = implode(",", $userCategories);
        $similarQuery = "SELECT d.*, v.company_name as vendor_name,
                        'Based on your rentals' as recommendation_reason
                        FROM devices d
                        LEFT JOIN vendors v ON d.vendor_id = v.id
                        WHERE d.category IN ($catList)
                        AND d.is_available = 1
                        AND d.id NOT IN (SELECT device_id FROM rentals WHERE user_id = $user_id)
                        ORDER BY d.created_at DESC
                        LIMIT 3";
        $similarResult = $conn->query($similarQuery);
        
        if ($similarResult && $similarResult->num_rows > 0) {
            while ($row = $similarResult->fetch_assoc()) {
                $recommendations[] = $row;
            }
        }
    }
}

// Strategy 2: Most popular devices (most rented)
$popularQuery = "SELECT d.*, v.company_name as vendor_name,
                COUNT(r.id) as rental_count,
                'Popular choice' as recommendation_reason
                FROM devices d
                LEFT JOIN vendors v ON d.vendor_id = v.id
                LEFT JOIN rentals r ON d.id = r.device_id
                WHERE d.is_available = 1
                GROUP BY d.id
                ORDER BY rental_count DESC
                LIMIT 4";
$popularResult = $conn->query($popularQuery);

$popularDevices = [];
if ($popularResult && $popularResult->num_rows > 0) {
    while ($row = $popularResult->fetch_assoc()) {
        // Avoid duplicates
        $isDuplicate = false;
        foreach ($recommendations as $rec) {
            if ($rec['id'] == $row['id']) {
                $isDuplicate = true;
                break;
            }
        }
        if (!$isDuplicate) {
            $popularDevices[] = $row;
        }
    }
}

// Strategy 3: Highly rated vendors' devices
$highRatedQuery = "SELECT d.*, v.company_name as vendor_name,
                  'Top rated vendor' as recommendation_reason
                  FROM devices d
                  LEFT JOIN vendors v ON d.vendor_id = v.id
                  WHERE d.is_available = 1
                  AND v.rating >= 4.0
                  ORDER BY v.rating DESC, d.created_at DESC
                  LIMIT 4";
$highRatedResult = $conn->query($highRatedQuery);

$highRatedDevices = [];
if ($highRatedResult && $highRatedResult->num_rows > 0) {
    while ($row = $highRatedResult->fetch_assoc()) {
        // Avoid duplicates
        $isDuplicate = false;
        foreach ($recommendations as $rec) {
            if ($rec['id'] == $row['id']) {
                $isDuplicate = true;
                break;
            }
        }
        foreach ($popularDevices as $pop) {
            if ($pop['id'] == $row['id']) {
                $isDuplicate = true;
                break;
            }
        }
        if (!$isDuplicate) {
            $highRatedDevices[] = $row;
        }
    }
}

// Combine all recommendations
$allRecommendations = array_merge($recommendations, $popularDevices, $highRatedDevices);

// Limit to 6 recommendations
$allRecommendations = array_slice($allRecommendations, 0, 6);

echo json_encode([
    "success" => true,
    "count" => count($allRecommendations),
    "recommendations" => $allRecommendations
]);

$conn->close();
?>
