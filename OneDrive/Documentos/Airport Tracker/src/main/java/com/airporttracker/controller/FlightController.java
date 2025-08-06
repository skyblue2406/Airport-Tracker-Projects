package com.airporttracker.controller;

import com.airporttracker.model.Flight;
import com.airporttracker.model.FlightDirection;
import com.airporttracker.model.FlightStatus;
import com.airporttracker.service.FlightTrackingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REST API Controller for Flight operations
 * Provides endpoints for CRUD operations on flights
 */
public class FlightController {
    
    private final FlightTrackingService flightService;
    private final ObjectMapper objectMapper;
    
    public FlightController(FlightTrackingService flightService) {
        this.flightService = flightService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * GET /api/flights
     * Retrieve all flights
     * @return JSON response with list of flights
     */
    public String getAllFlights() {
        try {
            List<Flight> flights = flightService.getAllFlights();
            return objectMapper.writeValueAsString(flights);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve flights: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/flights/{flightNumber}
     * Retrieve a specific flight by flight number
     * @param flightNumber The flight number
     * @return JSON response with flight details or error
     */
    public String getFlightByNumber(String flightNumber) {
        try {
            List<Flight> flights = flightService.getAllFlights();
            Optional<Flight> flight = flights.stream()
                .filter(f -> f.getFlightNumber().equalsIgnoreCase(flightNumber))
                .findFirst();
            
            if (flight.isPresent()) {
                return objectMapper.writeValueAsString(flight.get());
            } else {
                return "{\"error\": \"Flight not found with number: " + flightNumber + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve flight: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/flights/airport/{airportCode}/inbound
     * Retrieve inbound flights for a specific airport
     * @param airportCode The airport IATA code
     * @return JSON response with inbound flights
     */
    public String getInboundFlights(String airportCode) {
        try {
            List<Flight> inboundFlights = flightService.getInboundFlights(airportCode);
            return objectMapper.writeValueAsString(inboundFlights);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve inbound flights: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/flights/airport/{airportCode}/outbound
     * Retrieve outbound flights for a specific airport
     * @param airportCode The airport IATA code
     * @return JSON response with outbound flights
     */
    public String getOutboundFlights(String airportCode) {
        try {
            List<Flight> outboundFlights = flightService.getOutboundFlights(airportCode);
            return objectMapper.writeValueAsString(outboundFlights);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve outbound flights: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/flights/status/{status}
     * Retrieve flights by status
     * @param status The flight status
     * @return JSON response with flights matching the status
     */
    public String getFlightsByStatus(String status) {
        try {
            FlightStatus flightStatus = FlightStatus.valueOf(status.toUpperCase());
            List<Flight> flights = flightService.getFlightsByStatus(flightStatus);
            return objectMapper.writeValueAsString(flights);
        } catch (IllegalArgumentException e) {
            return "{\"error\": \"Invalid flight status: " + status + "\"}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve flights by status: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * POST /api/flights
     * Create a new flight
     * @param flightJson JSON representation of the flight
     * @return JSON response with created flight or error
     */
    public String createFlight(String flightJson) {
        try {
            Flight newFlight = objectMapper.readValue(flightJson, Flight.class);
            
            // Validate required fields
            if (newFlight.getFlightNumber() == null || newFlight.getFlightNumber().trim().isEmpty()) {
                return "{\"error\": \"Flight number is required\"}";
            }
            
            if (newFlight.getOriginAirport() == null || newFlight.getOriginAirport().trim().isEmpty()) {
                return "{\"error\": \"Origin airport is required\"}";
            }
            
            if (newFlight.getDestinationAirport() == null || newFlight.getDestinationAirport().trim().isEmpty()) {
                return "{\"error\": \"Destination airport is required\"}";
            }
            
            // Check if flight already exists
            List<Flight> flights = flightService.getAllFlights();
            boolean exists = flights.stream()
                .anyMatch(f -> f.getFlightNumber().equalsIgnoreCase(newFlight.getFlightNumber()));
            
            if (exists) {
                return "{\"error\": \"Flight with number " + newFlight.getFlightNumber() + " already exists\"}";
            }
            
            // Add the flight
            flightService.addFlight(newFlight);
            
            return objectMapper.writeValueAsString(newFlight);
        } catch (Exception e) {
            return "{\"error\": \"Failed to create flight: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * PUT /api/flights/{flightNumber}
     * Update an existing flight
     * @param flightNumber The flight number to update
     * @param flightJson JSON representation of the updated flight
     * @return JSON response with updated flight or error
     */
    public String updateFlight(String flightNumber, String flightJson) {
        try {
            Flight updatedFlight = objectMapper.readValue(flightJson, Flight.class);
            
            // Ensure the flight number matches
            updatedFlight.setFlightNumber(flightNumber);
            
            // Update the flight
            flightService.updateFlight(updatedFlight);
            
            return objectMapper.writeValueAsString(updatedFlight);
        } catch (Exception e) {
            return "{\"error\": \"Failed to update flight: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * PUT /api/flights/{flightNumber}/status
     * Update flight status
     * @param flightNumber The flight number
     * @param statusJson JSON with new status
     * @return JSON response with updated flight or error
     */
    public String updateFlightStatus(String flightNumber, String statusJson) {
        try {
            // Parse the status from JSON
            ObjectMapper mapper = new ObjectMapper();
            var statusNode = mapper.readTree(statusJson);
            String newStatus = statusNode.get("status").asText();
            
            FlightStatus flightStatus = FlightStatus.valueOf(newStatus.toUpperCase());
            
            // Find and update the flight
            List<Flight> flights = flightService.getAllFlights();
            Optional<Flight> flightOpt = flights.stream()
                .filter(f -> f.getFlightNumber().equalsIgnoreCase(flightNumber))
                .findFirst();
            
            if (flightOpt.isPresent()) {
                Flight flight = flightOpt.get();
                flight.setStatus(flightStatus);
                flightService.updateFlight(flight);
                
                return objectMapper.writeValueAsString(flight);
            } else {
                return "{\"error\": \"Flight not found with number: " + flightNumber + "\"}";
            }
        } catch (IllegalArgumentException e) {
            return "{\"error\": \"Invalid flight status\"}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to update flight status: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/flights/airport/{airportCode}/statistics
     * Get airport traffic statistics
     * @param airportCode The airport IATA code
     * @return JSON response with traffic statistics
     */
    public String getAirportStatistics(String airportCode) {
        try {
            var statistics = flightService.getAirportTrafficStatistics(airportCode);
            return objectMapper.writeValueAsString(statistics);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve airport statistics: " + e.getMessage() + "\"}";
        }
    }
}