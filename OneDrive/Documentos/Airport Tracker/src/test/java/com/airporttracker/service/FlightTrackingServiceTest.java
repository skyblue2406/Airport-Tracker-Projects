package com.airporttracker.service;

import com.airporttracker.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for FlightTrackingService
 */
class FlightTrackingServiceTest {
    
    @Mock
    private DataService dataService;
    
    private FlightTrackingService flightTrackingService;
    private Flight jfkToLaxFlight;
    private Flight laxToJfkFlight;
    private Flight ordToSfoFlight;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        flightTrackingService = new FlightTrackingService(dataService);
        
        LocalDateTime now = LocalDateTime.now();
        
        jfkToLaxFlight = new Flight(
            "AA1234",
            "American Airlines",
            "JFK",
            "LAX",
            now.plusHours(2),
            now.plusHours(7),
            FlightStatus.SCHEDULED,
            "Boeing 737"
        );
        jfkToLaxFlight.setPassengerCount(150);
        
        laxToJfkFlight = new Flight(
            "AA5678",
            "American Airlines",
            "LAX",
            "JFK",
            now.plusHours(3),
            now.plusHours(8),
            FlightStatus.BOARDING,
            "Boeing 777"
        );
        laxToJfkFlight.setPassengerCount(200);
        
        ordToSfoFlight = new Flight(
            "UA9999",
            "United Airlines",
            "ORD",
            "SFO",
            now.plusHours(1),
            now.plusHours(5),
            FlightStatus.DELAYED,
            "Airbus A320"
        );
        ordToSfoFlight.setPassengerCount(180);
    }
    
    @Test
    @DisplayName("Should add flight successfully")
    void shouldAddFlightSuccessfully() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        
        Flight retrievedFlight = flightTrackingService.getFlight("AA1234");
        assertEquals(jfkToLaxFlight, retrievedFlight);
    }
    
    @Test
    @DisplayName("Should throw exception when adding null flight")
    void shouldThrowExceptionWhenAddingNullFlight() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightTrackingService.addFlight(null);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when adding flight with null flight number")
    void shouldThrowExceptionWhenAddingFlightWithNullFlightNumber() {
        Flight flightWithNullNumber = new Flight();
        flightWithNullNumber.setAirline("Test Airlines");
        
        assertThrows(IllegalArgumentException.class, () -> {
            flightTrackingService.addFlight(flightWithNullNumber);
        });
    }
    
    @Test
    @DisplayName("Should update flight status successfully")
    void shouldUpdateFlightStatusSuccessfully() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        
        flightTrackingService.updateFlightStatus("AA1234", FlightStatus.DEPARTED);
        
        Flight updatedFlight = flightTrackingService.getFlight("AA1234");
        assertEquals(FlightStatus.DEPARTED, updatedFlight.getStatus());
    }
    
    @Test
    @DisplayName("Should handle update status for non-existent flight")
    void shouldHandleUpdateStatusForNonExistentFlight() {
        // Should not throw exception
        assertDoesNotThrow(() -> {
            flightTrackingService.updateFlightStatus("NONEXISTENT", FlightStatus.CANCELLED);
        });
    }
    
    @Test
    @DisplayName("Should get inbound flights correctly")
    void shouldGetInboundFlightsCorrectly() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> inboundToLax = flightTrackingService.getInboundFlights("LAX");
        
        assertEquals(1, inboundToLax.size());
        assertTrue(inboundToLax.contains(jfkToLaxFlight));
        assertFalse(inboundToLax.contains(laxToJfkFlight));
    }
    
    @Test
    @DisplayName("Should get outbound flights correctly")
    void shouldGetOutboundFlightsCorrectly() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> outboundFromLax = flightTrackingService.getOutboundFlights("LAX");
        
        assertEquals(1, outboundFromLax.size());
        assertTrue(outboundFromLax.contains(laxToJfkFlight));
        assertFalse(outboundFromLax.contains(jfkToLaxFlight));
    }
    
    @Test
    @DisplayName("Should get flights by direction correctly")
    void shouldGetFlightsByDirectionCorrectly() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> inboundToJfk = flightTrackingService.getFlightsByDirection("JFK", FlightDirection.INBOUND);
        List<Flight> outboundFromJfk = flightTrackingService.getFlightsByDirection("JFK", FlightDirection.OUTBOUND);
        List<Flight> transitThroughJfk = flightTrackingService.getFlightsByDirection("JFK", FlightDirection.TRANSIT);
        
        assertEquals(1, inboundToJfk.size());
        assertTrue(inboundToJfk.contains(laxToJfkFlight));
        
        assertEquals(1, outboundFromJfk.size());
        assertTrue(outboundFromJfk.contains(jfkToLaxFlight));
        
        assertEquals(1, transitThroughJfk.size());
        assertTrue(transitThroughJfk.contains(ordToSfoFlight));
    }
    
    @Test
    @DisplayName("Should get arriving flights within time window")
    void shouldGetArrivingFlightsWithinTimeWindow() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        
        LocalDateTime startTime = LocalDateTime.now().plusHours(6);
        LocalDateTime endTime = LocalDateTime.now().plusHours(9);
        
        List<Flight> arrivingFlights = flightTrackingService.getArrivingFlights("LAX", startTime, endTime);
        
        assertEquals(1, arrivingFlights.size());
        assertTrue(arrivingFlights.contains(jfkToLaxFlight));
    }
    
    @Test
    @DisplayName("Should get departing flights within time window")
    void shouldGetDepartingFlightsWithinTimeWindow() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        
        LocalDateTime startTime = LocalDateTime.now().plusHours(2);
        LocalDateTime endTime = LocalDateTime.now().plusHours(4);
        
        List<Flight> departingFlights = flightTrackingService.getDepartingFlights("LAX", startTime, endTime);
        
        assertEquals(1, departingFlights.size());
        assertTrue(departingFlights.contains(laxToJfkFlight));
    }
    
    @Test
    @DisplayName("Should get flights by status")
    void shouldGetFlightsByStatus() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> scheduledFlights = flightTrackingService.getFlightsByStatus(FlightStatus.SCHEDULED);
        List<Flight> boardingFlights = flightTrackingService.getFlightsByStatus(FlightStatus.BOARDING);
        List<Flight> delayedFlights = flightTrackingService.getFlightsByStatus(FlightStatus.DELAYED);
        
        assertEquals(1, scheduledFlights.size());
        assertTrue(scheduledFlights.contains(jfkToLaxFlight));
        
        assertEquals(1, boardingFlights.size());
        assertTrue(boardingFlights.contains(laxToJfkFlight));
        
        assertEquals(1, delayedFlights.size());
        assertTrue(delayedFlights.contains(ordToSfoFlight));
    }
    
    @Test
    @DisplayName("Should get delayed flights for airport")
    void shouldGetDelayedFlightsForAirport() {
        ordToSfoFlight.setStatus(FlightStatus.DELAYED);
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> delayedAtOrd = flightTrackingService.getDelayedFlights("ORD");
        List<Flight> delayedAtLax = flightTrackingService.getDelayedFlights("LAX");
        
        assertEquals(1, delayedAtOrd.size());
        assertTrue(delayedAtOrd.contains(ordToSfoFlight));
        
        assertEquals(0, delayedAtLax.size());
    }
    
    @Test
    @DisplayName("Should calculate airport traffic statistics correctly")
    void shouldCalculateAirportTrafficStatisticsCorrectly() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        
        FlightTrackingService.AirportTrafficStats stats = 
            flightTrackingService.getAirportTrafficStats("LAX");
        
        assertEquals("LAX", stats.getAirportCode());
        assertEquals(1, stats.getInboundFlights());
        assertEquals(1, stats.getOutboundFlights());
        assertEquals(2, stats.getTotalFlights());
        assertEquals(150, stats.getInboundPassengers());
        assertEquals(200, stats.getOutboundPassengers());
        assertEquals(350, stats.getTotalPassengers());
    }
    
    @Test
    @DisplayName("Should load flights from data service")
    void shouldLoadFlightsFromDataService() {
        List<Flight> mockFlights = Arrays.asList(jfkToLaxFlight, laxToJfkFlight);
        when(dataService.loadFlights()).thenReturn(mockFlights);
        
        flightTrackingService.loadFlights();
        
        verify(dataService).loadFlights();
        assertEquals(2, flightTrackingService.getAllFlights().size());
    }
    
    @Test
    @DisplayName("Should handle exception when loading flights")
    void shouldHandleExceptionWhenLoadingFlights() {
        when(dataService.loadFlights()).thenThrow(new RuntimeException("Database error"));
        
        assertDoesNotThrow(() -> {
            flightTrackingService.loadFlights();
        });
        
        verify(dataService).loadFlights();
    }
    
    @Test
    @DisplayName("Should save flights to data service")
    void shouldSaveFlightsToDataService() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        
        flightTrackingService.saveFlights();
        
        verify(dataService).saveFlights(any(List.class));
    }
    
    @Test
    @DisplayName("Should handle exception when saving flights")
    void shouldHandleExceptionWhenSavingFlights() {
        doThrow(new RuntimeException("File write error")).when(dataService).saveFlights(any(List.class));
        
        assertDoesNotThrow(() -> {
            flightTrackingService.saveFlights();
        });
        
        verify(dataService).saveFlights(any(List.class));
    }
    
    @Test
    @DisplayName("Should return all flights")
    void shouldReturnAllFlights() {
        flightTrackingService.addFlight(jfkToLaxFlight);
        flightTrackingService.addFlight(laxToJfkFlight);
        flightTrackingService.addFlight(ordToSfoFlight);
        
        List<Flight> allFlights = flightTrackingService.getAllFlights();
        
        assertEquals(3, allFlights.size());
        assertTrue(allFlights.contains(jfkToLaxFlight));
        assertTrue(allFlights.contains(laxToJfkFlight));
        assertTrue(allFlights.contains(ordToSfoFlight));
    }
}