package com.airporttracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Passenger model
 */
class PassengerTest {
    
    private Passenger passenger;
    private LocalDate dateOfBirth;
    
    @BeforeEach
    void setUp() {
        dateOfBirth = LocalDate.of(1990, 5, 15);
        
        passenger = new Passenger(
            "P000001",
            "John",
            "Doe",
            "john.doe@email.com",
            "+12345678901",
            dateOfBirth,
            "US",
            "US12345678",
            "AA1234"
        );
    }
    
    @Test
    @DisplayName("Should create passenger with all properties")
    void shouldCreatePassengerWithAllProperties() {
        assertEquals("P000001", passenger.getPassengerId());
        assertEquals("John", passenger.getFirstName());
        assertEquals("Doe", passenger.getLastName());
        assertEquals("john.doe@email.com", passenger.getEmail());
        assertEquals("+12345678901", passenger.getPhoneNumber());
        assertEquals(dateOfBirth, passenger.getDateOfBirth());
        assertEquals("US", passenger.getNationality());
        assertEquals("US12345678", passenger.getPassportNumber());
        assertEquals("AA1234", passenger.getFlightNumber());
        assertFalse(passenger.isCheckedIn()); // Default should be false
    }
    
    @Test
    @DisplayName("Should create passenger with empty constructor")
    void shouldCreatePassengerWithEmptyConstructor() {
        Passenger emptyPassenger = new Passenger();
        
        assertNull(emptyPassenger.getPassengerId());
        assertNull(emptyPassenger.getFirstName());
        assertNull(emptyPassenger.getLastName());
        assertNull(emptyPassenger.getEmail());
        assertNull(emptyPassenger.getPhoneNumber());
        assertNull(emptyPassenger.getDateOfBirth());
        assertNull(emptyPassenger.getNationality());
        assertNull(emptyPassenger.getPassportNumber());
        assertNull(emptyPassenger.getFlightNumber());
        assertFalse(emptyPassenger.isCheckedIn());
    }
    
    @Test
    @DisplayName("Should get full name correctly")
    void shouldGetFullNameCorrectly() {
        assertEquals("John Doe", passenger.getFullName());
        
        // Test with different names
        passenger.setFirstName("Jane");
        passenger.setLastName("Smith");
        assertEquals("Jane Smith", passenger.getFullName());
    }
    
    @Test
    @DisplayName("Should handle null names in full name")
    void shouldHandleNullNamesInFullName() {
        passenger.setFirstName(null);
        passenger.setLastName("Doe");
        assertEquals("null Doe", passenger.getFullName());
        
        passenger.setFirstName("John");
        passenger.setLastName(null);
        assertEquals("John null", passenger.getFullName());
        
        passenger.setFirstName(null);
        passenger.setLastName(null);
        assertEquals("null null", passenger.getFullName());
    }
    
    @Test
    @DisplayName("Should set and get all properties correctly")
    void shouldSetAndGetAllPropertiesCorrectly() {
        passenger.setSeatNumber("12A");
        passenger.setTicketClass(TicketClass.BUSINESS);
        passenger.setCheckedIn(true);
        passenger.setBoardingGroup("Group 1");
        
        assertEquals("12A", passenger.getSeatNumber());
        assertEquals(TicketClass.BUSINESS, passenger.getTicketClass());
        assertTrue(passenger.isCheckedIn());
        assertEquals("Group 1", passenger.getBoardingGroup());
    }
    
    @Test
    @DisplayName("Should test all ticket classes")
    void shouldTestAllTicketClasses() {
        passenger.setTicketClass(TicketClass.ECONOMY);
        assertEquals(TicketClass.ECONOMY, passenger.getTicketClass());
        
        passenger.setTicketClass(TicketClass.PREMIUM_ECONOMY);
        assertEquals(TicketClass.PREMIUM_ECONOMY, passenger.getTicketClass());
        
        passenger.setTicketClass(TicketClass.BUSINESS);
        assertEquals(TicketClass.BUSINESS, passenger.getTicketClass());
        
        passenger.setTicketClass(TicketClass.FIRST);
        assertEquals(TicketClass.FIRST, passenger.getTicketClass());
    }
    
    @Test
    @DisplayName("Should implement equals correctly")
    void shouldImplementEqualsCorrectly() {
        Passenger samePassenger = new Passenger(
            "P000001",
            "John",
            "Doe",
            "john.doe@email.com",
            "+12345678901",
            dateOfBirth,
            "US",
            "US12345678",
            "AA1234"
        );
        
        Passenger differentPassenger = new Passenger(
            "P000002",
            "Jane",
            "Smith",
            "jane.smith@email.com",
            "+19876543210",
            LocalDate.of(1985, 10, 20),
            "US",
            "US87654321",
            "UA5678"
        );
        
        Passenger sameIdDifferentData = new Passenger(
            "P000001",
            "Different",
            "Name",
            "different@email.com",
            "+10000000000",
            LocalDate.of(2000, 1, 1),
            "CA",
            "CA00000000",
            "DL9999"
        );
        
        // Test equality based on passenger ID
        assertEquals(passenger, samePassenger);
        assertEquals(passenger, sameIdDifferentData); // Should be equal because same ID
        assertNotEquals(passenger, differentPassenger);
        
        // Test reflexivity
        assertEquals(passenger, passenger);
        
        // Test null
        assertNotEquals(passenger, null);
        
        // Test different class
        assertNotEquals(passenger, "Not a passenger");
    }
    
    @Test
    @DisplayName("Should implement hashCode correctly")
    void shouldImplementHashCodeCorrectly() {
        Passenger samePassenger = new Passenger(
            "P000001",
            "John",
            "Doe",
            "john.doe@email.com",
            "+12345678901",
            dateOfBirth,
            "US",
            "US12345678",
            "AA1234"
        );
        
        Passenger sameIdDifferentData = new Passenger(
            "P000001",
            "Different",
            "Name",
            "different@email.com",
            "+10000000000",
            LocalDate.of(2000, 1, 1),
            "CA",
            "CA00000000",
            "DL9999"
        );
        
        // Objects that are equal should have the same hash code
        assertEquals(passenger.hashCode(), samePassenger.hashCode());
        assertEquals(passenger.hashCode(), sameIdDifferentData.hashCode());
    }
    
    @Test
    @DisplayName("Should handle null passenger ID in equals and hashCode")
    void shouldHandleNullPassengerIdInEqualsAndHashCode() {
        Passenger passengerWithNullId = new Passenger();
        Passenger anotherPassengerWithNullId = new Passenger();
        
        assertEquals(passengerWithNullId, anotherPassengerWithNullId);
        assertEquals(passengerWithNullId.hashCode(), anotherPassengerWithNullId.hashCode());
        
        assertNotEquals(passenger, passengerWithNullId);
        assertNotEquals(passengerWithNullId, passenger);
    }
    
    @Test
    @DisplayName("Should generate meaningful toString")
    void shouldGenerateMeaningfulToString() {
        passenger.setSeatNumber("12A");
        passenger.setTicketClass(TicketClass.ECONOMY);
        passenger.setCheckedIn(true);
        passenger.setBoardingGroup("Group 3");
        
        String toString = passenger.toString();
        
        assertTrue(toString.contains("P000001"));
        assertTrue(toString.contains("John"));
        assertTrue(toString.contains("Doe"));
        assertTrue(toString.contains("john.doe@email.com"));
        assertTrue(toString.contains("+12345678901"));
        assertTrue(toString.contains("US"));
        assertTrue(toString.contains("US12345678"));
        assertTrue(toString.contains("AA1234"));
        assertTrue(toString.contains("12A"));
        assertTrue(toString.contains("ECONOMY"));
        assertTrue(toString.contains("true"));
        assertTrue(toString.contains("Group 3"));
    }
    
    @Test
    @DisplayName("Should handle check-in status changes")
    void shouldHandleCheckInStatusChanges() {
        assertFalse(passenger.isCheckedIn());
        
        passenger.setCheckedIn(true);
        assertTrue(passenger.isCheckedIn());
        
        passenger.setCheckedIn(false);
        assertFalse(passenger.isCheckedIn());
    }
    
    @Test
    @DisplayName("Should handle empty and null strings")
    void shouldHandleEmptyAndNullStrings() {
        passenger.setFirstName("");
        passenger.setLastName(null);
        passenger.setEmail("");
        passenger.setPhoneNumber(null);
        passenger.setNationality("");
        passenger.setPassportNumber(null);
        passenger.setFlightNumber("");
        passenger.setSeatNumber(null);
        passenger.setBoardingGroup("");
        
        assertEquals("", passenger.getFirstName());
        assertNull(passenger.getLastName());
        assertEquals("", passenger.getEmail());
        assertNull(passenger.getPhoneNumber());
        assertEquals("", passenger.getNationality());
        assertNull(passenger.getPassportNumber());
        assertEquals("", passenger.getFlightNumber());
        assertNull(passenger.getSeatNumber());
        assertEquals("", passenger.getBoardingGroup());
    }
    
    @Test
    @DisplayName("Should handle date of birth edge cases")
    void shouldHandleDateOfBirthEdgeCases() {
        // Test very old date
        LocalDate oldDate = LocalDate.of(1900, 1, 1);
        passenger.setDateOfBirth(oldDate);
        assertEquals(oldDate, passenger.getDateOfBirth());
        
        // Test recent date
        LocalDate recentDate = LocalDate.now().minusYears(18);
        passenger.setDateOfBirth(recentDate);
        assertEquals(recentDate, passenger.getDateOfBirth());
        
        // Test null date
        passenger.setDateOfBirth(null);
        assertNull(passenger.getDateOfBirth());
    }
}