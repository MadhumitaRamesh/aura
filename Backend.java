import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.File;
import java.nio.file.Files;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Backend {

    private static Connection dbConnection;

    public static void main(String[] args) throws IOException {
        // Initialize Database
        try {
            initDB();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to connect to DB. Running in DEMO MODE.");
            dbConnection = null;
        }

        // Start Server
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        
        // Static File Handler (Serves HTML, CSS, JS)
        server.createContext("/", new StaticHandler());
        
        // API Handlers
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/pulse", new PulseHandler());
        server.createContext("/api/profile", new ProfileHandler());
        
        server.setExecutor(null); // creates a default executor
        System.out.println("Java Backend running on http://localhost:8000");
        server.start();
    }

    private static void initDB() throws Exception {
        // Connect to MySQL (Change 'root' password if needed)
        // Note: Using "aura" database. You might need to create it first.
        String url = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String pass = ""; // Default assumption, might be empty

        // First connect without DB to create it
        Connection tempConn = DriverManager.getConnection(url, user, pass);
        Statement stmt = tempConn.createStatement();
        stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS aura");
        tempConn.close();

        // Connect to aura DB
        dbConnection = DriverManager.getConnection(url + "aura", user, pass);
        System.out.println("Connected to MySQL Database 'aura'");

        // Create Users Table
        Statement s = dbConnection.createStatement();
        s.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100), " +
                "email VARCHAR(100) UNIQUE, " +
                "password VARCHAR(100), " + // In real app, hash this!
                "vibe VARCHAR(50) DEFAULT 'Available', " +
                "timezone VARCHAR(50) DEFAULT 'IST'" +
                ")");
    }

    // --- Handlers ---

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String uri = t.getRequestURI().getPath();
            if (uri.equals("/")) uri = "/index.html";
            
            File file = new File("." + uri);
            if (!file.exists()) {
                String response = "404 Not Found";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            String mimeType = "text/html";
            if (uri.endsWith(".css")) mimeType = "text/css";
            if (uri.endsWith(".js")) mimeType = "application/javascript";
            if (uri.endsWith(".png")) mimeType = "image/png";

            t.getResponseHeaders().set("Content-Type", mimeType);
            t.sendResponseHeaders(200, file.length());
            OutputStream os = t.getResponseBody();
            Files.copy(file.toPath(), os);
            os.close();
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if (!"POST".equalsIgnoreCase(t.getRequestMethod())) {
                sendResponse(t, 405, "Method Not Allowed");
                return;
            }
            
            String body = new BufferedReader(new InputStreamReader(t.getRequestBody()))
                .lines().collect(Collectors.joining("\n"));
            
            // Simple JSON parsing (Manual to avoid dependencies)
            String email = extractJson(body, "email");
            String password = extractJson(body, "password");

            if (dbConnection == null) {
                // Demo Mode Fallback
                if ("admin@aura.com".equals(email) && "admin".equals(password)) {
                     sendResponse(t, 200, "{\"user\": {\"name\": \"Demo Admin\", \"email\": \"admin@aura.com\", \"id\": 1}}");
                } else {
                     sendResponse(t, 401, "{\"message\": \"Invalid Credentials (Demo: use admin@aura.com / admin)\"}");
                }
                return;
            }

            try {
                PreparedStatement ps = dbConnection.prepareStatement("SELECT * FROM users WHERE email = ? AND password = ?");
                ps.setString(1, email);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    String json = String.format("{\"user\": {\"name\": \"%s\", \"email\": \"%s\", \"id\": %d}}", 
                        rs.getString("name"), rs.getString("email"), rs.getInt("id"));
                    sendResponse(t, 200, json);
                } else {
                    sendResponse(t, 401, "{\"message\": \"Invalid Credentials\"}");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(t, 500, "Database Error");
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
             if (!"POST".equalsIgnoreCase(t.getRequestMethod())) {
                sendResponse(t, 405, "Method Not Allowed");
                return;
            }
            
            String body = new BufferedReader(new InputStreamReader(t.getRequestBody()))
                .lines().collect(Collectors.joining("\n"));
            
            String name = extractJson(body, "name");
            String email = extractJson(body, "email");
            String password = extractJson(body, "password");

            if (dbConnection == null) {
                sendResponse(t, 200, "{\"message\": \"Registration Simulated (Demo Mode)\"}");
                return;
            }

            try {
                PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO users (name, email, password) VALUES (?, ?, ?)");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.executeUpdate();
                sendResponse(t, 200, "{\"message\": \"Registered Successfully\"}");
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(t, 400, "{\"message\": \"Email already exists or DB Error\"}");
            }
        }
    }

    static class PulseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
             String response = "[{\"name\": \"Arjun\", \"status\": \"Available\", \"location\": \"New Delhi\", \"time\": \"IST\"}, " +
                               "{\"name\": \"Priya\", \"status\": \"Focusing\", \"location\": \"Bangalore\", \"time\": \"IST\"}, " +
                               "{\"name\": \"Rohan\", \"status\": \"Available\", \"location\": \"Mumbai\", \"time\": \"IST\"}, " +
                               "{\"name\": \"Ananya\", \"status\": \"Focusing\", \"location\": \"Hyderabad\", \"time\": \"IST\"}]";
             sendResponse(t, 200, response);
        }
    }

    static class ProfileHandler implements HttpHandler {
        // In-memory storage for Demo Mode
        private static java.util.Map<String, String> profileData = new java.util.HashMap<>();
        static {
            profileData.put("name", "Demo User");
            profileData.put("timezone", "Asia/Kolkata");
            profileData.put("image", "");
        }

        @Override
        public void handle(HttpExchange t) throws IOException {
             if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                 String body = new String(t.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                 String name = extractJson(body, "name");
                 // Simple extraction fallback since extractJson is basic
                 if (name != null && !name.isEmpty()) profileData.put("name", name);
                 
                 // manual parse for other fields since extractJson might be limited
                 // (In a real app use a JSON library)
                 if (body.contains("\"image\":")) {
                     int start = body.indexOf("\"image\":") + 9;
                     int end = body.indexOf("\"", start); 
                     if (start > 8 && end > start) {
                         // Very hacky parsing for demo
                         String img = body.substring(start - 1).split("\"")[1]; 
                         profileData.put("image", img);
                     }
                 }
                 
                 sendResponse(t, 200, "{\"message\": \"Profile Updated\"}");
             } else {
                 String json = String.format("{\"name\": \"%s\", \"timezone\": \"%s\", \"image\": \"%s\"}", 
                    profileData.get("name"), profileData.get("timezone"), profileData.get("image"));
                 sendResponse(t, 200, json);
             }
        }
    }

    // --- Helpers ---

    private static void sendResponse(HttpExchange t, int statusCode, String response) throws IOException {
        t.getResponseHeaders().set("Content-Type", "application/json");
        t.sendResponseHeaders(statusCode, response.length());
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    // Very naive JSON extractor for {"key": "value"} structure
    private static String extractJson(String json, String key) {
        String pattern = "\"" + key + "\":\\s*\"([^\"]+)\"";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }
}
