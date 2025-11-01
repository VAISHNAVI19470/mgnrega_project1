package backend;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

public class MgnregaServer {
    private static final int PORT = 8080;
    private static final String FRONTEND_DIR = "frontend";
    private static final String DATA_FILE = "backend/data/districts.json";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Serve frontend files and API from same server
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            File file = new File(FRONTEND_DIR + path);
            if (file.exists() && !file.isDirectory()) {
                String mime = guessMime(path);
                exchange.getResponseHeaders().set("Content-Type", mime + "; charset=UTF-8");
                byte[] bytes = Files.readAllBytes(file.toPath());
                exchange.sendResponseHeaders(200, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            } else {
                exchange.sendResponseHeaders(404, 0);
                exchange.getResponseBody().close();
            }
        });

        // API: /api/districts  -> returns full data
        server.createContext("/api/districts", exchange -> {
            String json = readDataFile();
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            byte[] b = json.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, b.length);
            exchange.getResponseBody().write(b);
            exchange.getResponseBody().close();
        });

        // API: /api/district?name=Name  -> returns single district object
        server.createContext("/api/district", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String name = null;
            if (query != null && query.contains("name=")) {
                name = query.split("name=")[1];
                name = java.net.URLDecoder.decode(name, "UTF-8");
            }
            String json = readDataFile();
            if (name == null) {
                // return 400
                String resp = "{\"error\":\"Missing district name\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(400, resp.getBytes("UTF-8").length);
                exchange.getResponseBody().write(resp.getBytes("UTF-8"));
                exchange.getResponseBody().close();
                return;
            }
            // find district
            String result = findDistrict(json, name);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            byte[] b = result.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, b.length);
            exchange.getResponseBody().write(b);
            exchange.getResponseBody().close();
        });

        server.start();
        System.out.println("Server running at http://localhost:" + PORT);
    }

    private static String readDataFile() {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(DATA_FILE));
            return new String(bytes, "UTF-8");
        } catch (Exception e) {
            return "{\"error\":\"Data file missing\"}";
        }
    }

    private static String findDistrict(String json, String name) {
        // simple search in JSON string (data file structure known)
        try {
            String lower = name.toLowerCase();
            // naive: find "district": "Name"
            int idx = json.indexOf("\"district\":");
            int pos = 0;
            while (idx >= 0) {
                int start = json.indexOf("\"", idx + 11) + 1;
                int end = json.indexOf("\"", start);
                String dname = json.substring(start, end);
                if (dname.equalsIgnoreCase(name)) {
                    // find object boundaries: back to '{' before this district
                    int objStart = json.lastIndexOf("{", start - 1);
                    // find end '}' after end
                    int objEnd = json.indexOf("}", end);
                    // extend to include nested objects until balanced braces
                    int balance = 0;
                    int i = objStart;
                    for (; i < json.length(); i++) {
                        if (json.charAt(i) == '{') balance++;
                        else if (json.charAt(i) == '}') balance--;
                        if (balance == 0 && i > objStart) { objEnd = i; break; }
                    }
                    if (objStart >=0 && objEnd >= objStart) {
                        return json.substring(objStart, objEnd+1);
                    }
                }
                pos = end;
                idx = json.indexOf("\"district\":", pos);
            }
            return "{\"error\":\"District not found\"}";
        } catch (Exception e) {
            return "{\"error\":\"Search failed\"}";
        }
    }

    private static String guessMime(String path) {
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".json")) return "application/json";
        return "text/html";
    }
}
