package com.airporttracker.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple health check controller for monitoring application status
 */
public class HealthController {
    
    /**
     * Returns the health status of the application
     * @return Map containing health status information
     */
    public Map<String, Object> getHealthStatus() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("service", "Airport Tracker");
        health.put("version", "1.0.0");
        
        // Add basic system information
        Map<String, Object> system = new HashMap<>();
        system.put("javaVersion", System.getProperty("java.version"));
        system.put("osName", System.getProperty("os.name"));
        system.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        system.put("maxMemory", Runtime.getRuntime().maxMemory());
        system.put("freeMemory", Runtime.getRuntime().freeMemory());
        
        health.put("system", system);
        
        return health;
    }
    
    /**
     * Simple readiness check
     * @return true if application is ready to serve requests
     */
    public boolean isReady() {
        // In a real application, this would check database connectivity,
        // external service availability, etc.
        return true;
    }
    
    /**
     * Simple liveness check
     * @return true if application is alive
     */
    public boolean isAlive() {
        return true;
    }
}