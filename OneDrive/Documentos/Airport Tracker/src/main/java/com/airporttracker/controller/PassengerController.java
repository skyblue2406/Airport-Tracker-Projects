package com.airporttracker.controller;

import com.airporttracker.model.Passenger;
import com.airporttracker.model.TicketClass;
import com.airporttracker.service.CsvDataService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST API Controller for Passenger operations
 * Provides endpoints for CRUD operations on passengers
 */
public class PassengerController {
    
    private final CsvDataService dataService;
    private final ObjectMapper objectMapper;
    
    public PassengerController(CsvDataService dataService) {
        this.dataService = dataService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * GET /api/passengers
     * Retrieve all passengers
     * @return JSON response with list of passengers
     */
    public String getAllPassengers() {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            return objectMapper.writeValueAsString(passengers);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve passengers: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/passengers/{passengerId}
     * Retrieve a specific passenger by ID
     * @param passengerId The passenger ID
     * @return JSON response with passenger details or error
     */
    public String getPassengerById(String passengerId) {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            Optional<Passenger> passenger = passengers.stream()
                .filter(p -> p.getPassengerId().equals(passengerId))
                .findFirst();
            
            if (passenger.isPresent()) {
                return objectMapper.writeValueAsString(passenger.get());
            } else {
                return "{\"error\": \"Passenger not found with ID: " + passengerId + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve passenger: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/passengers/flight/{flightNumber}
     * Retrieve passengers for a specific flight
     * @param flightNumber The flight number
     * @return JSON response with passengers on the flight
     */
    public String getPassengersByFlight(String flightNumber) {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            List<Passenger> flightPassengers = passengers.stream()
                .filter(p -> p.getFlightNumber().equalsIgnoreCase(flightNumber))
                .collect(Collectors.toList());
            
            return objectMapper.writeValueAsString(flightPassengers);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve passengers for flight: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/passengers/checkedin
     * Retrieve all checked-in passengers
     * @return JSON response with checked-in passengers
     */
    public String getCheckedInPassengers() {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            List<Passenger> checkedInPassengers = passengers.stream()
                .filter(Passenger::isCheckedIn)
                .collect(Collectors.toList());
            
            return objectMapper.writeValueAsString(checkedInPassengers);
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve checked-in passengers: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/passengers/class/{ticketClass}
     * Retrieve passengers by ticket class
     * @param ticketClass The ticket class (ECONOMY, BUSINESS, FIRST)
     * @return JSON response with passengers in the specified class
     */
    public String getPassengersByClass(String ticketClass) {
        try {
            TicketClass tClass = TicketClass.valueOf(ticketClass.toUpperCase());
            List<Passenger> passengers = dataService.loadPassengers();
            List<Passenger> classPassengers = passengers.stream()
                .filter(p -> p.getTicketClass() == tClass)
                .collect(Collectors.toList());
            
            return objectMapper.writeValueAsString(classPassengers);
        } catch (IllegalArgumentException e) {
            return "{\"error\": \"Invalid ticket class: " + ticketClass + "\"}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve passengers by class: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * POST /api/passengers
     * Create a new passenger
     * @param passengerJson JSON representation of the passenger
     * @return JSON response with created passenger or error
     */
    public String createPassenger(String passengerJson) {
        try {
            Passenger newPassenger = objectMapper.readValue(passengerJson, Passenger.class);
            
            // Validate required fields
            if (newPassenger.getPassengerId() == null || newPassenger.getPassengerId().trim().isEmpty()) {
                return "{\"error\": \"Passenger ID is required\"}";
            }
            
            if (newPassenger.getFirstName() == null || newPassenger.getFirstName().trim().isEmpty()) {
                return "{\"error\": \"First name is required\"}";
            }
            
            if (newPassenger.getLastName() == null || newPassenger.getLastName().trim().isEmpty()) {
                return "{\"error\": \"Last name is required\"}";
            }
            
            if (newPassenger.getFlightNumber() == null || newPassenger.getFlightNumber().trim().isEmpty()) {
                return "{\"error\": \"Flight number is required\"}";
            }
            
            // Check if passenger already exists
            List<Passenger> passengers = dataService.loadPassengers();
            boolean exists = passengers.stream()
                .anyMatch(p -> p.getPassengerId().equals(newPassenger.getPassengerId()));
            
            if (exists) {
                return "{\"error\": \"Passenger with ID " + newPassenger.getPassengerId() + " already exists\"}";
            }
            
            // Add the passenger to the list and save
            passengers.add(newPassenger);
            dataService.savePassengers(passengers);
            
            return objectMapper.writeValueAsString(newPassenger);
        } catch (Exception e) {
            return "{\"error\": \"Failed to create passenger: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * PUT /api/passengers/{passengerId}
     * Update an existing passenger
     * @param passengerId The passenger ID to update
     * @param passengerJson JSON representation of the updated passenger
     * @return JSON response with updated passenger or error
     */
    public String updatePassenger(String passengerId, String passengerJson) {
        try {
            Passenger updatedPassenger = objectMapper.readValue(passengerJson, Passenger.class);
            
            // Ensure the passenger ID matches
            updatedPassenger.setPassengerId(passengerId);
            
            List<Passenger> passengers = dataService.loadPassengers();
            
            // Find and update the passenger
            boolean found = false;
            for (int i = 0; i < passengers.size(); i++) {
                if (passengers.get(i).getPassengerId().equals(passengerId)) {
                    passengers.set(i, updatedPassenger);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                return "{\"error\": \"Passenger not found with ID: " + passengerId + "\"}";
            }
            
            dataService.savePassengers(passengers);
            
            return objectMapper.writeValueAsString(updatedPassenger);
        } catch (Exception e) {
            return "{\"error\": \"Failed to update passenger: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * PUT /api/passengers/{passengerId}/checkin
     * Check in a passenger
     * @param passengerId The passenger ID
     * @return JSON response with updated passenger or error
     */
    public String checkInPassenger(String passengerId) {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            
            Optional<Passenger> passengerOpt = passengers.stream()
                .filter(p -> p.getPassengerId().equals(passengerId))
                .findFirst();
            
            if (passengerOpt.isPresent()) {
                Passenger passenger = passengerOpt.get();
                passenger.setCheckedIn(true);
                
                // Update the passenger in the list
                for (int i = 0; i < passengers.size(); i++) {
                    if (passengers.get(i).getPassengerId().equals(passengerId)) {
                        passengers.set(i, passenger);
                        break;
                    }
                }
                
                dataService.savePassengers(passengers);
                
                return objectMapper.writeValueAsString(passenger);
            } else {
                return "{\"error\": \"Passenger not found with ID: " + passengerId + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to check in passenger: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * DELETE /api/passengers/{passengerId}
     * Delete a passenger
     * @param passengerId The passenger ID to delete
     * @return JSON response with success message or error
     */
    public String deletePassenger(String passengerId) {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            
            boolean removed = passengers.removeIf(p -> p.getPassengerId().equals(passengerId));
            
            if (removed) {
                dataService.savePassengers(passengers);
                return "{\"message\": \"Passenger deleted successfully\"}";
            } else {
                return "{\"error\": \"Passenger not found with ID: " + passengerId + "\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"Failed to delete passenger: " + e.getMessage() + "\"}";
        }
    }
    
    /**
     * GET /api/passengers/flight/{flightNumber}/statistics
     * Get passenger statistics for a flight
     * @param flightNumber The flight number
     * @return JSON response with passenger statistics
     */
    public String getFlightPassengerStatistics(String flightNumber) {
        try {
            List<Passenger> passengers = dataService.loadPassengers();
            List<Passenger> flightPassengers = passengers.stream()
                .filter(p -> p.getFlightNumber().equalsIgnoreCase(flightNumber))
                .collect(Collectors.toList());
            
            long totalPassengers = flightPassengers.size();
            long checkedInCount = flightPassengers.stream().mapToLong(p -> p.isCheckedIn() ? 1 : 0).sum();
            long economyCount = flightPassengers.stream().mapToLong(p -> p.getTicketClass() == TicketClass.ECONOMY ? 1 : 0).sum();
            long businessCount = flightPassengers.stream().mapToLong(p -> p.getTicketClass() == TicketClass.BUSINESS ? 1 : 0).sum();
            long firstCount = flightPassengers.stream().mapToLong(p -> p.getTicketClass() == TicketClass.FIRST ? 1 : 0).sum();
            
            String statistics = String.format(
                "{\"flightNumber\": \"%s\", \"totalPassengers\": %d, \"checkedIn\": %d, \"notCheckedIn\": %d, \"economy\": %d, \"business\": %d, \"first\": %d}",
                flightNumber, totalPassengers, checkedInCount, totalPassengers - checkedInCount, economyCount, businessCount, firstCount
            );
            
            return statistics;
        } catch (Exception e) {
            return "{\"error\": \"Failed to retrieve passenger statistics: " + e.getMessage() + "\"}";
        }
    }
}