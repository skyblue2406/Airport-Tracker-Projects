package com.airporttracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Airport model
 */
class AirportTest {
    
    private Airport airport;
    
    @BeforeEach
    void setUp() {
        airport = new Airport(
            "JFK",
            "John F. Kennedy International Airport",
            "New York",
            "NY",
            40.6413,
            -73.7781,
            "America/New_York"
        );
    }
    
    @Test
    @DisplayName("Should create airport with all properties")
    void shouldCreateAirportWithAllProperties() {
        assertEquals("JFK", airport.getIataCode());
        assertEquals("John F. Kennedy International Airport", airport.getName());
        assertEquals("New York", airport.getCity());
        assertEquals("NY", airport.getState());
        assertEquals(40.6413, airport.getLatitude(), 0.0001);
        assertEquals(-73.7781, airport.getLongitude(), 0.0001);
        assertEquals("America/New_York", airport.getTimezone());
    }
    
    @Test
    @DisplayName("Should create airport with empty constructor")
    void shouldCreateAirportWithEmptyConstructor() {
        Airport emptyAirport = new Airport();
        
        assertNull(emptyAirport.getIataCode());
        assertNull(emptyAirport.getName());
        assertNull(emptyAirport.getCity());
        assertNull(emptyAirport.getState());
        assertEquals(0.0, emptyAirport.getLatitude());
        assertEquals(0.0, emptyAirport.getLongitude());
        assertNull(emptyAirport.getTimezone());
    }
    
    @Test
    @DisplayName("Should set and get all properties correctly")
    void shouldSetAndGetAllPropertiesCorrectly() {
        Airport testAirport = new Airport();
        
        testAirport.setIataCode("LAX");
        testAirport.setName("Los Angeles International Airport");
        testAirport.setCity("Los Angeles");
        testAirport.setState("CA");
        testAirport.setLatitude(33.9425);
        testAirport.setLongitude(-118.4081);
        testAirport.setTimezone("America/Los_Angeles");
        
        assertEquals("LAX", testAirport.getIataCode());
        assertEquals("Los Angeles International Airport", testAirport.getName());
        assertEquals("Los Angeles", testAirport.getCity());
        assertEquals("CA", testAirport.getState());
        assertEquals(33.9425, testAirport.getLatitude(), 0.0001);
        assertEquals(-118.4081, testAirport.getLongitude(), 0.0001);
        assertEquals("America/Los_Angeles", testAirport.getTimezone());
    }
    
    @Test
    @DisplayName("Should implement equals correctly")
    void shouldImplementEqualsCorrectly() {
        Airport sameAirport = new Airport(
            "JFK",
            "John F. Kennedy International Airport",
            "New York",
            "NY",
            40.6413,
            -73.7781,
            "America/New_York"
        );
        
        Airport differentAirport = new Airport(
            "LAX",
            "Los Angeles International Airport",
            "Los Angeles",
            "CA",
            33.9425,
            -118.4081,
            "America/Los_Angeles"
        );
        
        Airport sameCodeDifferentName = new Airport(
            "JFK",
            "Different Name",
            "Different City",
            "Different State",
            0.0,
            0.0,
            "Different/Timezone"
        );
        
        // Test equality based on IATA code
        assertEquals(airport, sameAirport);
        assertEquals(airport, sameCodeDifferentName); // Should be equal because same IATA code
        assertNotEquals(airport, differentAirport);
        
        // Test reflexivity
        assertEquals(airport, airport);
        
        // Test null
        assertNotEquals(airport, null);
        
        // Test different class
        assertNotEquals(airport, "Not an airport");
    }
    
    @Test
    @DisplayName("Should implement hashCode correctly")
    void shouldImplementHashCodeCorrectly() {
        Airport sameAirport = new Airport(
            "JFK",
            "John F. Kennedy International Airport",
            "New York",
            "NY",
            40.6413,
            -73.7781,
            "America/New_York"
        );
        
        Airport sameCodeDifferentName = new Airport(
            "JFK",
            "Different Name",
            "Different City",
            "Different State",
            0.0,
            0.0,
            "Different/Timezone"
        );
        
        // Objects that are equal should have the same hash code
        assertEquals(airport.hashCode(), sameAirport.hashCode());
        assertEquals(airport.hashCode(), sameCodeDifferentName.hashCode());
    }
    
    @Test
    @DisplayName("Should handle null IATA code in equals and hashCode")
    void shouldHandleNullIataCodeInEqualsAndHashCode() {
        Airport airportWithNullCode = new Airport();
        Airport anotherAirportWithNullCode = new Airport();
        
        assertEquals(airportWithNullCode, anotherAirportWithNullCode);
        assertEquals(airportWithNullCode.hashCode(), anotherAirportWithNullCode.hashCode());
        
        assertNotEquals(airport, airportWithNullCode);
        assertNotEquals(airportWithNullCode, airport);
    }
    
    @Test
    @DisplayName("Should generate meaningful toString")
    void shouldGenerateMeaningfulToString() {
        String toString = airport.toString();
        
        assertTrue(toString.contains("JFK"));
        assertTrue(toString.contains("John F. Kennedy International Airport"));
        assertTrue(toString.contains("New York"));
        assertTrue(toString.contains("NY"));
        assertTrue(toString.contains("40.6413"));
        assertTrue(toString.contains("-73.7781"));
        assertTrue(toString.contains("America/New_York"));
    }
    
    @Test
    @DisplayName("Should handle extreme coordinate values")
    void shouldHandleExtremeCoordinateValues() {
        Airport extremeAirport = new Airport();
        
        // Test extreme latitude values
        extremeAirport.setLatitude(90.0);
        assertEquals(90.0, extremeAirport.getLatitude());
        
        extremeAirport.setLatitude(-90.0);
        assertEquals(-90.0, extremeAirport.getLatitude());
        
        // Test extreme longitude values
        extremeAirport.setLongitude(180.0);
        assertEquals(180.0, extremeAirport.getLongitude());
        
        extremeAirport.setLongitude(-180.0);
        assertEquals(-180.0, extremeAirport.getLongitude());
    }
    
    @Test
    @DisplayName("Should handle empty and null strings")
    void shouldHandleEmptyAndNullStrings() {
        Airport testAirport = new Airport();
        
        testAirport.setIataCode("");
        testAirport.setName(null);
        testAirport.setCity("");
        testAirport.setState(null);
        testAirport.setTimezone("");
        
        assertEquals("", testAirport.getIataCode());
        assertNull(testAirport.getName());
        assertEquals("", testAirport.getCity());
        assertNull(testAirport.getState());
        assertEquals("", testAirport.getTimezone());
    }
}