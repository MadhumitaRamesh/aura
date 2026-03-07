<?php
require_once 'db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(["message" => "Method Not Allowed"]);
    exit;
}

try {
    $stmt = $db->query("SELECT name, vibe, timezone, image_url FROM users");
    $users = [];
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        // Map keys to match the frontend expectations
        $users[] = [
            "name" => $row['name'],
            "status" => $row['vibe'] ? $row['vibe'] : 'Available',
            "location" => $row['timezone'] ? $row['timezone'] : 'IST',
            "time" => date("h:i A"),
            "image" => $row['image_url'] ? $row['image_url'] : ''
        ];
    }
    
    echo json_encode($users);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
}
?>
