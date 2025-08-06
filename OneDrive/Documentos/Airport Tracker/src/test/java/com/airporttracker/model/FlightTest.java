package com.airporttracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Flight model
 */
class FlightTest {
    
    private Flight flight;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    
    @BeforeEach
    void setUp() {
        departureTime = LocalDateTime.of(2024, 1, 15, 10, 30);
        arrivalTime = LocalDateTime.of(2024, 1, 15, 14, 45);
        
        flight = new Flight(
            "AA1234",
            "American Airlines",
            "JFK",
            "LAX",
            departureTime,
            arrivalTime,
            FlightStatus.SCHEDULED,
            "Boeing 737"
        );
    }
    
    @Test
    @DisplayName("Should create flight with all properties")
    void shouldCreateFlightWithAllProperties() {
        assertEquals("AA1234", flight.getFlightNumber());
        assertEquals("American Airlines", flight.getAirline());
        assertEquals("JFK", flight.getOriginAirport());
        assertEquals("LAX", flight.getDestinationAirport());
        assertEquals(departureTime, flight.getDepartureTime());
        assertEquals(arrivalTime, flight.getArrivalTime());
        assertEquals(FlightStatus.SCHEDULED, flight.getStatus());
        assertEquals("Boeing 737", flight.getAircraft());
    }
    
    @Test
    @DisplayName("Should correctly identify inbound flights")
    void shouldCorrectlyIdentifyInboundFlights() {
        assertTrue(flight.isInbound("LAX"));
        assertFalse(flight.isInbound("JFK"));
        assertFalse(flight.isInbound("ORD"));
    }
    
    @Test
    @DisplayName("Should correctly identify outbound flights")
    void shouldCorrectlyIdentifyOutboundFlights() {
        assertTrue(flight.isOutbound("JFK"));
        assertFalse(flight.isOutbound("LAX"));
        assertFalse(flight.isOutbound("ORD"));
    }
    
    @Test
    @DisplayName("Should return correct flight direction")
    void shouldReturnCorrectFlightDirection() {
        assertEquals(FlightDirection.INBOUND, flight.getDirection("LAX"));
        assertEquals(FlightDirection.OUTBOUND, flight.getDirection("JFK"));
        assertEquals(FlightDirection.TRANSIT, flight.getDirection("ORD"));
    }
    
    @Test
    @DisplayName("Should handle null airport codes gracefully")
    void shouldHandleNullAirportCodesGracefully() {
        assertFalse(flight.isInbound(null));
        assertFalse(flight.isOutbound(null));
        assertEquals(FlightDirection.TRANSIT, flight.getDirection(null));
    }
    
    @Test
    @DisplayName("Should handle flights with null origin or destination")
    void shouldHandleFlightsWithNullOriginOrDestination() {
        Flight flightWithNullOrigin = new Flight();
        flightWithNullOrigin.setDestinationAirport("LAX");
        
        assertTrue(flightWithNullOrigin.isInbound("LAX"));
        assertFalse(flightWithNullOrigin.isOutbound("LAX"));
        
        Flight flightWithNullDestination = new Flight();
        flightWithNullDestination.setOriginAirport("JFK");
        
        assertFalse(flightWithNullDestination.isInbound("JFK"));
        assertTrue(flightWithNullDestination.isOutbound("JFK"));
    }
    
    @Test
    @DisplayName("Should set and get all properties correctly")
    void shouldSetAndGetAllPropertiesCorrectly() {
        flight.setGate("A12");
        flight.setTerminal("T1");
        flight.setPassengerCount(180);
        
        assertEquals("A12", flight.getGate());
        assertEquals("T1", flight.getTerminal());
        assertEquals(180, flight.getPassengerCount());
    }
    
    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        Flight sameFlight = new Flight(
            "AA1234",
            "American Airlines",
            "JFK",
            "LAX",
            departureTime,
            arrivalTime,
            FlightStatus.SCHEDULED,
            "Boeing 737"
        );
        
        Flight differentFlight = new Flight(
            "UA5678",
            "United Airlines",
            "ORD",
            "SFO",
            departureTime.plusHours(2),
            arrivalTime.plusHours(2),
            FlightStatus.DELAYED,
            "Boeing 777"
        );
        
        assertEquals(flight, sameFlight);
        assertNotEquals(flight, differentFlight);
        assertEquals(flight.hashCode(), sameFlight.hashCode());
    }
    
    @Test
    @DisplayName("Should generate meaningful toString")
    void shouldGenerateMeaningfulToString() {
        String toString = flight.toString();
        
        assertTrue(toString.contains("AA1234"));
        assertTrue(toString.contains("American Airlines"));
        assertTrue(toString.contains("JFK"));
        assertTrue(toString.contains("LAX"));
    }
    
    @Test
    @DisplayName("Should handle empty constructor")
    void shouldHandleEmptyConstructor() {
        Flight emptyFlight = new Flight();
        
        assertNull(emptyFlight.getFlightNumber());
        assertNull(emptyFlight.getAirline());
        assertNull(emptyFlight.getOriginAirport());
        assertNull(emptyFlight.getDestinationAirport());
    }
}