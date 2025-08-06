package com.airporttracker.service;

import com.airporttracker.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CsvDataService
 */
class CsvDataServiceTest {
    
    @TempDir
    Path tempDir;
    
    private CsvDataService csvDataService;
    private Airport testAirport;
    private Flight testFlight;
    private Passenger testPassenger;
    
    @BeforeEach
    void setUp() {
        csvDataService = new CsvDataService();
        
        testAirport = new Airport(
            "JFK",
            "John F. Kennedy International Airport",
            "New York",
            "NY",
            40.6413,
            -73.7781,
            "America/New_York"
        );
        
        testFlight = new Flight(
            "AA1234",
            "American Airlines",
            "JFK",
            "LAX",
            LocalDateTime.of(2024, 1, 15, 10, 30),
            LocalDateTime.of(2024, 1, 15, 14, 45),
            FlightStatus.SCHEDULED,
            "Boeing 737"
        );
        testFlight.setGate("A12");
        testFlight.setTerminal("T1");
        testFlight.setPassengerCount(150);
        
        testPassenger = new Passenger(
            "P000001",
            "John",
            "Doe",
            "john.doe@email.com",
            "+12345678901",
            LocalDate.of(1990, 5, 15),
            "US",
            "US12345678",
            "AA1234"
        );
        testPassenger.setSeatNumber("12A");
        testPassenger.setTicketClass(TicketClass.ECONOMY);
        testPassenger.setCheckedIn(true);
        testPassenger.setBoardingGroup("Group 3");
    }
    
    @Test
    @DisplayName("Should generate US airports correctly")
    void shouldGenerateUSAirportsCorrectly() {
        List<Airport> airports = csvDataService.generateUSAirports();
        
        assertNotNull(airports);
        assertFalse(airports.isEmpty());
        assertTrue(airports.size() >= 20); // Should have at least 20 major US airports
        
        // Check for some major airports
        assertTrue(airports.stream().anyMatch(a -> "JFK".equals(a.getIataCode())));
        assertTrue(airports.stream().anyMatch(a -> "LAX".equals(a.getIataCode())));
        assertTrue(airports.stream().anyMatch(a -> "ORD".equals(a.getIataCode())));
        
        // Verify airport data integrity
        for (Airport airport : airports) {
            assertNotNull(airport.getIataCode());
            assertNotNull(airport.getName());
            assertNotNull(airport.getCity());
            assertNotNull(airport.getState());
            assertNotNull(airport.getTimezone());
            assertTrue(airport.getLatitude() >= -90 && airport.getLatitude() <= 90);
            assertTrue(airport.getLongitude() >= -180 && airport.getLongitude() <= 180);
        }
    }
    
    @Test
    @DisplayName("Should generate flights correctly")
    void shouldGenerateFlightsCorrectly() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 10);
        
        assertNotNull(flights);
        assertEquals(10, flights.size());
        
        for (Flight flight : flights) {
            assertNotNull(flight.getFlightNumber());
            assertNotNull(flight.getAirline());
            assertNotNull(flight.getOriginAirport());
            assertNotNull(flight.getDestinationAirport());
            assertNotNull(flight.getDepartureTime());
            assertNotNull(flight.getArrivalTime());
            assertNotNull(flight.getStatus());
            assertNotNull(flight.getAircraft());
            
            // Origin and destination should be different
            assertNotEquals(flight.getOriginAirport(), flight.getDestinationAirport());
            
            // Arrival should be after departure
            assertTrue(flight.getArrivalTime().isAfter(flight.getDepartureTime()));
            
            // Passenger count should be reasonable
            assertTrue(flight.getPassengerCount() >= 50 && flight.getPassengerCount() <= 350);
        }
    }
    
    @Test
    @DisplayName("Should generate passengers correctly")
    void shouldGeneratePassengersCorrectly() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 5);
        List<Passenger> passengers = csvDataService.generatePassengers(flights, 100);
        
        assertNotNull(passengers);
        assertEquals(100, passengers.size());
        
        for (Passenger passenger : passengers) {
            assertNotNull(passenger.getPassengerId());
            assertNotNull(passenger.getFirstName());
            assertNotNull(passenger.getLastName());
            assertNotNull(passenger.getEmail());
            assertNotNull(passenger.getPhoneNumber());
            assertNotNull(passenger.getDateOfBirth());
            assertNotNull(passenger.getNationality());
            assertNotNull(passenger.getPassportNumber());
            assertNotNull(passenger.getFlightNumber());
            assertNotNull(passenger.getSeatNumber());
            assertNotNull(passenger.getTicketClass());
            assertNotNull(passenger.getBoardingGroup());
            
            // Verify passenger ID format
            assertTrue(passenger.getPassengerId().startsWith("P"));
            
            // Verify email format
            assertTrue(passenger.getEmail().contains("@"));
            
            // Verify phone number format
            assertTrue(passenger.getPhoneNumber().startsWith("+1"));
            
            // Verify nationality
            assertEquals("US", passenger.getNationality());
            
            // Verify passport format
            assertTrue(passenger.getPassportNumber().startsWith("US"));
            
            // Verify flight number exists in flights
            assertTrue(flights.stream().anyMatch(f -> f.getFlightNumber().equals(passenger.getFlightNumber())));
        }
    }
    
    @Test
    @DisplayName("Should handle empty flight list when generating passengers")
    void shouldHandleEmptyFlightListWhenGeneratingPassengers() {
        List<Flight> emptyFlights = List.of();
        
        assertThrows(Exception.class, () -> {
            csvDataService.generatePassengers(emptyFlights, 10);
        });
    }
    
    @Test
    @DisplayName("Should handle zero passenger count")
    void shouldHandleZeroPassengerCount() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 5);
        List<Passenger> passengers = csvDataService.generatePassengers(flights, 0);
        
        assertNotNull(passengers);
        assertTrue(passengers.isEmpty());
    }
    
    @Test
    @DisplayName("Should handle zero flight count")
    void shouldHandleZeroFlightCount() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 0);
        
        assertNotNull(flights);
        assertTrue(flights.isEmpty());
    }
    
    @Test
    @DisplayName("Should handle empty airport list when generating flights")
    void shouldHandleEmptyAirportListWhenGeneratingFlights() {
        List<Airport> emptyAirports = List.of();
        
        assertThrows(Exception.class, () -> {
            csvDataService.generateFlights(emptyAirports, 10);
        });
    }
    
    @Test
    @DisplayName("Should handle single airport when generating flights")
    void shouldHandleSingleAirportWhenGeneratingFlights() {
        List<Airport> singleAirport = List.of(testAirport);
        
        // Should not be able to generate flights with only one airport
        // as origin and destination must be different
        assertThrows(Exception.class, () -> {
            csvDataService.generateFlights(singleAirport, 10);
        });
    }
    
    @Test
    @DisplayName("Should generate unique flight numbers")
    void shouldGenerateUniqueFlightNumbers() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 50);
        
        long uniqueFlightNumbers = flights.stream()
            .map(Flight::getFlightNumber)
            .distinct()
            .count();
        
        assertEquals(50, uniqueFlightNumbers);
    }
    
    @Test
    @DisplayName("Should generate unique passenger IDs")
    void shouldGenerateUniquePassengerIds() {
        List<Airport> airports = csvDataService.generateUSAirports();
        List<Flight> flights = csvDataService.generateFlights(airports, 5);
        List<Passenger> passengers = csvDataService.generatePassengers(flights, 50);
        
        long uniquePassengerIds = passengers.stream()
            .map(Passenger::getPassengerId)
            .distinct()
            .count();
        
        assertEquals(50, uniquePassengerIds);
    }
    
    @Test
    @DisplayName("Should load airports when file doesn't exist")
    void shouldLoadAirportsWhenFileDoesntExist() {
        // This will generate airports since file doesn't exist
        List<Airport> airports = csvDataService.loadAirports();
        
        assertNotNull(airports);
        assertFalse(airports.isEmpty());
    }
    
    @Test
    @DisplayName("Should load flights when file doesn't exist")
    void shouldLoadFlightsWhenFileDoesntExist() {
        List<Flight> flights = csvDataService.loadFlights();
        
        assertNotNull(flights);
        // Should be empty since no file exists and no airports provided
        assertTrue(flights.isEmpty());
    }
    
    @Test
    @DisplayName("Should load passengers when file doesn't exist")
    void shouldLoadPassengersWhenFileDoesntExist() {
        List<Passenger> passengers = csvDataService.loadPassengers();
        
        assertNotNull(passengers);
        // Should be empty since no file exists
        assertTrue(passengers.isEmpty());
    }
}