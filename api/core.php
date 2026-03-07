<?php
require_once 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $data = json_decode(file_get_contents('php://input'), true);
    $key = $data['key'] ?? '';
    $value = $data['value'] ?? '';

    if (empty($key)) {
        http_response_code(400);
        echo json_encode(["message" => "Key is required"]);
        exit;
    }

    try {
        // SQLite UPSERT syntax (requires SQLite 3.24.0+)
        // If an older SQLite is used, REPLACE INTO can also work depending on the schema structure.
        $stmt = $db->prepare("INSERT INTO core_data (key_name, value_data) VALUES (:key, :value) ON CONFLICT(key_name) DO UPDATE SET value_data=excluded.value_data");
        $stmt->execute([':key' => $key, ':value' => $value]);
        echo json_encode(["success" => true]);
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $key = $_GET['key'] ?? '';

    if (empty($key)) {
        http_response_code(400);
        echo json_encode(["message" => "Key parameter is required"]);
        exit;
    }

    try {
        $stmt = $db->prepare("SELECT value_data FROM core_data WHERE key_name = :key");
        $stmt->execute([':key' => $key]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($row) {
            echo json_encode(["value" => $row['value_data']]);
        } else {
            http_response_code(404);
            echo json_encode(["value" => null]);
        }
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else {
    http_response_code(405);
    echo json_encode(["message" => "Method Not Allowed"]);
}
?>
