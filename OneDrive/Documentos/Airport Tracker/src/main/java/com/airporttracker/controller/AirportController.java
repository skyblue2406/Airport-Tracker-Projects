package com.airporttracker.controller;

import com.airporttracker.model.Airport;
import com.airporttracker.service.DataService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

/**
 * REST API Controller for Airport operations
 * Provides endpoints for CRUD operations on airports
 */
public class AirportController {
    
    private final DataService dataService;
    private final ObjectMapper objectMapper;
    
    public AirportController(DataService dataService) {
        this.dataService = dataService;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * GET /api/airports
     * Retrieve all airports
     * @return JSON response with list of airports
     */
    public String getAllAirports() {
        try {
            List<Airport> airports = dataService.loadAirports();
            return objectMapper.writeValueAsString(airports);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve airports: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/airports/{iataCode}
     * Retrieve a specific airport by IATA code
     * @param iataCode The IATA code of the airport
     * @return JSON response with airport details or error
     */
    public String getAirportByCode(String iataCode) {
        try {
            List<Airport> airports = dataService.loadAirports();
            Optional<Airport> airport = airports.stream()
                .filter(a -> a.getIataCode().equalsIgnoreCase(iataCode))
                .findFirst();
            
            if (airport.isPresent()) {
                return objectMapper.writeValueAsString(airport.get());
            } else {
                return "{\"error\": \"Airport not found with IATA code: " + iataCode + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve airport: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * POST /api/airports
     * Create a new airport
     * @param airportJson JSON representation of the airport
     * @return JSON response with created airport or error
     */
    public String createAirport(String airportJson) {
        try {
            Airport newAirport = objectMapper.readValue(airportJson, Airport.class);
            
            // Validate required fields
            if (newAirport.getIataCode() == null || newAirport.getIataCode().trim().isEmpty()) {
                return "{\"error\": \"IATA code is required\"}";
            }
            
            if (newAirport.getName() == null || newAirport.getName().trim().isEmpty()) {
                return "{\"error\": \"Airport name is required\"}";
            }
            
            // Check if airport already exists
            List<Airport> airports = dataService.loadAirports();
            boolean exists = airports.stream()
                .anyMatch(a -> a.getIataCode().equalsIgnoreCase(newAirport.getIataCode()));
            
            if (exists) {
                return "{\"error\": \"Airport with IATA code " + newAirport.getIataCode() + " already exists\"}";
            }
            
            // Add to list and save
            airports.add(newAirport);
            dataService.saveAirports(airports);
            
            return objectMapper.writeValueAsString(newAirport);
        } catch (Exception e) {
            return "{\"error\": \"Failed to create airport: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * PUT /api/airports/{iataCode}
     * Update an existing airport
     * @param iataCode The IATA code of the airport to update
     * @param airportJson JSON representation of the updated airport
     * @return JSON response with updated airport or error
     */
    public String updateAirport(String iataCode, String airportJson) {
        try {
            Airport updatedAirport = objectMapper.readValue(airportJson, Airport.class);
            
            List<Airport> airports = dataService.loadAirports();
            
            // Find the airport to update
            for (int i = 0; i < airports.size(); i++) {
                Airport airport = airports.get(i);
                if (airport.getIataCode().equalsIgnoreCase(iataCode)) {
                    // Update the airport (keep the original IATA code)
                    updatedAirport.setIataCode(iataCode);
                    airports.set(i, updatedAirport);
                    
                    // Save the updated list
                    dataService.saveAirports(airports);
                    
                    return objectMapper.writeValueAsString(updatedAirport);
                }
            }
            
            return "{\"error\": \"Airport not found with IATA code: " + iataCode + "\"}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to update airport: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * DELETE /api/airports/{iataCode}
     * Delete an airport
     * @param iataCode The IATA code of the airport to delete
     * @return JSON response with success message or error
     */
    public String deleteAirport(String iataCode) {
        try {
            List<Airport> airports = dataService.loadAirports();
            
            boolean removed = airports.removeIf(airport -> 
                airport.getIataCode().equalsIgnoreCase(iataCode));
            
            if (removed) {
                dataService.saveAirports(airports);
                return "{\"message\": \"Airport with IATA code " + iataCode + " deleted successfully\"}";
            } else {
                return "{\"error\": \"Airport not found with IATA code: " + iataCode + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to delete airport: " + e.getMessage() + "\"}";
        }
    }
}