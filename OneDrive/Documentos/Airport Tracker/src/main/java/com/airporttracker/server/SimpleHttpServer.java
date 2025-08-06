package com.airporttracker.server;

import com.airporttracker.controller.AirportController;
import com.airporttracker.controller.FlightController;
import com.airporttracker.controller.PassengerController;
import com.airporttracker.controller.HealthController;
import com.airporttracker.service.CsvDataService;
import com.airporttracker.service.FlightTrackingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Simple HTTP Server for Airport Tracker REST API
 */
public class SimpleHttpServer {
    
    private final HttpServer server;
    private final AirportController airportController;
    private final FlightController flightController;
    private final PassengerController passengerController;
    private final HealthController healthController;
    private final Gson gson;
    
    public SimpleHttpServer(int port) throws IOException {
        // Initialize Gson
        this.gson = new Gson();
        
        // Initialize services
        CsvDataService dataService = new CsvDataService();
        FlightTrackingService flightService = new FlightTrackingService(dataService);
        
        // Initialize controllers
        this.airportController = new AirportController(dataService);
        this.flightController = new FlightController(flightService);
        this.passengerController = new PassengerController(dataService);
        this.healthController = new HealthController();
        
        // Load initial data
        flightService.loadFlights();
        
        // Create HTTP server bound to localhost
        // Try to create server with specified port, fallback to dynamic port if it fails
        HttpServer tempServer;
        try {
            tempServer = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        } catch (java.net.BindException e) {
            System.out.println("Port " + port + " is not available, trying dynamic port assignment...");
            tempServer = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        }
        this.server = tempServer;
        setupRoutes();
        server.setExecutor(Executors.newFixedThreadPool(10));
    }
    
    private void setupRoutes() {
        // Health endpoints
        server.createContext("/api/health", new HealthHandler());
        server.createContext("/api/health/ready", new ReadyHandler());
        server.createContext("/api/health/alive", new AliveHandler());
        
        // Airport endpoints
        server.createContext("/api/airports", new AirportHandler());
        
        // Flight endpoints
        server.createContext("/api/flights", new FlightHandler());
        
        // Passenger endpoints
        server.createContext("/api/passengers", new PassengerHandler());
        
        // Root endpoint
        server.createContext("/", new RootHandler());
    }
    
    public void start() {
        server.start();
        int actualPort = server.getAddress().getPort();
        System.out.println("Airport Tracker HTTP Server started successfully!");
        System.out.println("Server Address: " + server.getAddress());
        System.out.println("Port: " + actualPort);
        System.out.println("API Base URL: http://localhost:" + actualPort + "/api");
        System.out.println("Health Check: http://localhost:" + actualPort + "/api/health");
        System.out.println("Ready for Postman testing!");
    }
    
    public void stop() {
        server.stop(0);
        System.out.println("Server stopped");
    }
    
    // Helper method to read request body
    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream inputStream = exchange.getRequestBody();
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
    
    // Helper method to send response
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
    
    // Root handler
    private class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{\"message\": \"Airport Tracker API\", \"version\": \"1.0.0\", \"endpoints\": [\"/api/health\", \"/api/airports\", \"/api/flights\", \"/api/passengers\"]}";
            sendResponse(exchange, response, 200);
        }
    }
    
    // Health handlers
    private class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String response = gson.toJson(healthController.getHealthStatus());
                sendResponse(exchange, response, 200);
            } else {
                sendResponse(exchange, "{\"error\": \"Method not allowed\"}", 405);
            }
        }
    }
    
    private class ReadyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, Object> readyStatus = new HashMap<>();
                readyStatus.put("ready", healthController.isReady());
                String response = gson.toJson(readyStatus);
                sendResponse(exchange, response, 200);
            } else {
                sendResponse(exchange, "{\"error\": \"Method not allowed\"}", 405);
            }
        }
    }
    
    private class AliveHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, Object> aliveStatus = new HashMap<>();
                aliveStatus.put("alive", healthController.isAlive());
                String response = gson.toJson(aliveStatus);
                sendResponse(exchange, response, 200);
            } else {
                sendResponse(exchange, "{\"error\": \"Method not allowed\"}", 405);
            }
        }
    }
    
    // Airport handler
    private class AirportHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] pathParts = path.split("/");
            
            try {
                if ("OPTIONS".equals(method)) {
                    sendResponse(exchange, "", 200);
                    return;
                }
                
                if ("GET".equals(method)) {
                    if (pathParts.length == 3) { // /api/airports
                        String response = airportController.getAllAirports();
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 4) { // /api/airports/{code}
                        String code = pathParts[3];
                        String response = airportController.getAirportByCode(code);
                        sendResponse(exchange, response, 200);
                    }
                } else if ("POST".equals(method) && pathParts.length == 3) {
                    String requestBody = readRequestBody(exchange);
                    String response = airportController.createAirport(requestBody);
                    sendResponse(exchange, response, 201);
                } else if ("PUT".equals(method) && pathParts.length == 4) {
                    String code = pathParts[3];
                    String requestBody = readRequestBody(exchange);
                    String response = airportController.updateAirport(code, requestBody);
                    sendResponse(exchange, response, 200);
                } else if ("DELETE".equals(method) && pathParts.length == 4) {
                    String code = pathParts[3];
                    String response = airportController.deleteAirport(code);
                    sendResponse(exchange, response, 200);
                } else {
                    sendResponse(exchange, "{\"error\": \"Not found\"}", 404);
                }
            } catch (Exception e) {
                sendResponse(exchange, "{\"error\": \"Internal server error: " + e.getMessage() + "\"}", 500);
            }
        }
    }
    
    // Flight handler
    private class FlightHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] pathParts = path.split("/");
            
            try {
                if ("OPTIONS".equals(method)) {
                    sendResponse(exchange, "", 200);
                    return;
                }
                
                if ("GET".equals(method)) {
                    if (pathParts.length == 3) { // /api/flights
                        String response = flightController.getAllFlights();
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 4) { // /api/flights/{flightNumber}
                        String flightNumber = pathParts[3];
                        String response = flightController.getFlightByNumber(flightNumber);
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 6 && "airport".equals(pathParts[3])) {
                        String airportCode = pathParts[4];
                        String direction = pathParts[5];
                        
                        if ("inbound".equals(direction)) {
                            String response = flightController.getInboundFlights(airportCode);
                            sendResponse(exchange, response, 200);
                        } else if ("outbound".equals(direction)) {
                            String response = flightController.getOutboundFlights(airportCode);
                            sendResponse(exchange, response, 200);
                        } else if ("statistics".equals(direction)) {
                            String response = flightController.getAirportStatistics(airportCode);
                            sendResponse(exchange, response, 200);
                        }
                    } else if (pathParts.length == 5 && "status".equals(pathParts[3])) {
                        String status = pathParts[4];
                        String response = flightController.getFlightsByStatus(status);
                        sendResponse(exchange, response, 200);
                    }
                } else if ("POST".equals(method) && pathParts.length == 3) {
                    String requestBody = readRequestBody(exchange);
                    String response = flightController.createFlight(requestBody);
                    sendResponse(exchange, response, 201);
                } else if ("PUT".equals(method)) {
                    if (pathParts.length == 4) { // /api/flights/{flightNumber}
                        String flightNumber = pathParts[3];
                        String requestBody = readRequestBody(exchange);
                        String response = flightController.updateFlight(flightNumber, requestBody);
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 5 && "status".equals(pathParts[4])) {
                        String flightNumber = pathParts[3];
                        String requestBody = readRequestBody(exchange);
                        String response = flightController.updateFlightStatus(flightNumber, requestBody);
                        sendResponse(exchange, response, 200);
                    }
                } else {
                    sendResponse(exchange, "{\"error\": \"Not found\"}", 404);
                }
            } catch (Exception e) {
                sendResponse(exchange, "{\"error\": \"Internal server error: " + e.getMessage() + "\"}", 500);
            }
        }
    }
    
    // Passenger handler
    private class PassengerHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] pathParts = path.split("/");
            
            try {
                if ("OPTIONS".equals(method)) {
                    sendResponse(exchange, "", 200);
                    return;
                }
                
                if ("GET".equals(method)) {
                    if (pathParts.length == 3) { // /api/passengers
                        String response = passengerController.getAllPassengers();
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 4) { // /api/passengers/{id}
                        String id = pathParts[3];
                        if ("checkedin".equals(id)) {
                            String response = passengerController.getCheckedInPassengers();
                            sendResponse(exchange, response, 200);
                        } else {
                            String response = passengerController.getPassengerById(id);
                            sendResponse(exchange, response, 200);
                        }
                    } else if (pathParts.length == 5) {
                        if ("flight".equals(pathParts[3])) {
                            String flightNumber = pathParts[4];
                            String response = passengerController.getPassengersByFlight(flightNumber);
                            sendResponse(exchange, response, 200);
                        } else if ("class".equals(pathParts[3])) {
                            String ticketClass = pathParts[4];
                            String response = passengerController.getPassengersByClass(ticketClass);
                            sendResponse(exchange, response, 200);
                        }
                    } else if (pathParts.length == 6 && "flight".equals(pathParts[3]) && "statistics".equals(pathParts[5])) {
                        String flightNumber = pathParts[4];
                        String response = passengerController.getFlightPassengerStatistics(flightNumber);
                        sendResponse(exchange, response, 200);
                    }
                } else if ("POST".equals(method) && pathParts.length == 3) {
                    String requestBody = readRequestBody(exchange);
                    String response = passengerController.createPassenger(requestBody);
                    sendResponse(exchange, response, 201);
                } else if ("PUT".equals(method)) {
                    if (pathParts.length == 4) { // /api/passengers/{id}
                        String id = pathParts[3];
                        String requestBody = readRequestBody(exchange);
                        String response = passengerController.updatePassenger(id, requestBody);
                        sendResponse(exchange, response, 200);
                    } else if (pathParts.length == 5 && "checkin".equals(pathParts[4])) {
                        String id = pathParts[3];
                        String response = passengerController.checkInPassenger(id);
                        sendResponse(exchange, response, 200);
                    }
                } else if ("DELETE".equals(method) && pathParts.length == 4) {
                    String id = pathParts[3];
                    String response = passengerController.deletePassenger(id);
                    sendResponse(exchange, response, 200);
                } else {
                    sendResponse(exchange, "{\"error\": \"Not found\"}", 404);
                }
            } catch (Exception e) {
                sendResponse(exchange, "{\"error\": \"Internal server error: " + e.getMessage() + "\"}", 500);
            }
        }
    }
}