package com.airporttracker.service;

import com.airporttracker.model.Flight;
import com.airporttracker.model.FlightDirection;
import com.airporttracker.model.FlightStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for tracking flights with inbound/outbound logic
 */
public class FlightTrackingService {
    private static final Logger logger = LoggerFactory.getLogger(FlightTrackingService.class);
    
    private final Map<String, Flight> flights = new ConcurrentHashMap<>();
    private final DataService dataService;

    public FlightTrackingService(DataService dataService) {
        this.dataService = dataService;
    }

    /**
     * Add a new flight to the tracking system
     */
    public void addFlight(Flight flight) {
        if (flight == null || flight.getFlightNumber() == null) {
            throw new IllegalArgumentException("Flight and flight number cannot be null");
        }
        
        flights.put(flight.getFlightNumber(), flight);
        logger.info("Added flight: {}", flight.getFlightNumber());
    }

    /**
     * Update flight status
     */
    public void updateFlightStatus(String flightNumber, FlightStatus status) {
        Flight flight = flights.get(flightNumber);
        if (flight != null) {
            flight.setStatus(status);
            logger.info("Updated flight {} status to {}", flightNumber, status);
        } else {
            logger.warn("Flight {} not found for status update", flightNumber);
        }
    }

    /**
     * Update an existing flight
     */
    public void updateFlight(Flight flight) {
        if (flight == null || flight.getFlightNumber() == null) {
            throw new IllegalArgumentException("Flight and flight number cannot be null");
        }
        
        flights.put(flight.getFlightNumber(), flight);
        logger.info("Updated flight: {}", flight.getFlightNumber());
    }

    /**
     * Get all inbound flights for a specific airport
     */
    public List<Flight> getInboundFlights(String airportCode) {
        return flights.values().stream()
                .filter(flight -> flight.isInbound(airportCode))
                .collect(Collectors.toList());
    }

    /**
     * Get all outbound flights for a specific airport
     */
    public List<Flight> getOutboundFlights(String airportCode) {
        return flights.values().stream()
                .filter(flight -> flight.isOutbound(airportCode))
                .collect(Collectors.toList());
    }

    /**
     * Get flights by direction for a specific airport
     */
    public List<Flight> getFlightsByDirection(String airportCode, FlightDirection direction) {
        return flights.values().stream()
                .filter(flight -> flight.getDirection(airportCode) == direction)
                .collect(Collectors.toList());
    }

    /**
     * Get flights arriving within a time window
     */
    public List<Flight> getArrivingFlights(String airportCode, LocalDateTime startTime, LocalDateTime endTime) {
        return getInboundFlights(airportCode).stream()
                .filter(flight -> flight.getArrivalTime() != null)
                .filter(flight -> !flight.getArrivalTime().isBefore(startTime) && 
                                !flight.getArrivalTime().isAfter(endTime))
                .sorted((f1, f2) -> f1.getArrivalTime().compareTo(f2.getArrivalTime()))
                .collect(Collectors.toList());
    }

    /**
     * Get flights departing within a time window
     */
    public List<Flight> getDepartingFlights(String airportCode, LocalDateTime startTime, LocalDateTime endTime) {
        return getOutboundFlights(airportCode).stream()
                .filter(flight -> flight.getDepartureTime() != null)
                .filter(flight -> !flight.getDepartureTime().isBefore(startTime) && 
                                !flight.getDepartureTime().isAfter(endTime))
                .sorted((f1, f2) -> f1.getDepartureTime().compareTo(f2.getDepartureTime()))
                .collect(Collectors.toList());
    }

    /**
     * Get flight by flight number
     */
    public Flight getFlight(String flightNumber) {
        return flights.get(flightNumber);
    }

    /**
     * Get all flights
     */
    public List<Flight> getAllFlights() {
        return flights.values().stream().collect(Collectors.toList());
    }

    /**
     * Get flights by status
     */
    public List<Flight> getFlightsByStatus(FlightStatus status) {
        return flights.values().stream()
                .filter(flight -> flight.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Get delayed flights for an airport
     */
    public List<Flight> getDelayedFlights(String airportCode) {
        return flights.values().stream()
                .filter(flight -> flight.getStatus() == FlightStatus.DELAYED)
                .filter(flight -> flight.isInbound(airportCode) || flight.isOutbound(airportCode))
                .collect(Collectors.toList());
    }

    /**
     * Calculate airport traffic statistics
     */
    public AirportTrafficStats getAirportTrafficStatistics(String airportCode) {
        return getAirportTrafficStats(airportCode);
    }

    /**
     * Calculate airport traffic statistics
     */
    public AirportTrafficStats getAirportTrafficStats(String airportCode) {
        List<Flight> inbound = getInboundFlights(airportCode);
        List<Flight> outbound = getOutboundFlights(airportCode);
        
        int totalPassengersInbound = inbound.stream()
                .mapToInt(Flight::getPassengerCount)
                .sum();
        
        int totalPassengersOutbound = outbound.stream()
                .mapToInt(Flight::getPassengerCount)
                .sum();
        
        return new AirportTrafficStats(
                airportCode,
                inbound.size(),
                outbound.size(),
                totalPassengersInbound,
                totalPassengersOutbound
        );
    }

    /**
     * Load flights from data service
     */
    public void loadFlights() {
        try {
            List<Flight> loadedFlights = dataService.loadFlights();
            loadedFlights.forEach(this::addFlight);
            logger.info("Loaded {} flights from data service", loadedFlights.size());
        } catch (Exception e) {
            logger.error("Error loading flights from data service", e);
        }
    }

    /**
     * Save flights to data service
     */
    public void saveFlights() {
        try {
            dataService.saveFlights(getAllFlights());
            logger.info("Saved {} flights to data service", flights.size());
        } catch (Exception e) {
            logger.error("Error saving flights to data service", e);
        }
    }

    /**
     * Inner class for airport traffic statistics
     */
    public static class AirportTrafficStats {
        private final String airportCode;
        private final int inboundFlights;
        private final int outboundFlights;
        private final int inboundPassengers;
        private final int outboundPassengers;

        public AirportTrafficStats(String airportCode, int inboundFlights, int outboundFlights,
                                   int inboundPassengers, int outboundPassengers) {
            this.airportCode = airportCode;
            this.inboundFlights = inboundFlights;
            this.outboundFlights = outboundFlights;
            this.inboundPassengers = inboundPassengers;
            this.outboundPassengers = outboundPassengers;
        }

        // Getters
        public String getAirportCode() { return airportCode; }
        public int getInboundFlights() { return inboundFlights; }
        public int getOutboundFlights() { return outboundFlights; }
        public int getInboundPassengers() { return inboundPassengers; }
        public int getOutboundPassengers() { return outboundPassengers; }
        public int getTotalFlights() { return inboundFlights + outboundFlights; }
        public int getTotalPassengers() { return inboundPassengers + outboundPassengers; }
    }
}