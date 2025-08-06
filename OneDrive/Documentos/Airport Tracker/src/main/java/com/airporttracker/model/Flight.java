package com.airporttracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a flight with origin, destination, and timing information
 */
public class Flight {
    @JsonProperty("flightNumber")
    private String flightNumber;
    
    @JsonProperty("airline")
    private String airline;
    
    @JsonProperty("originAirport")
    private String originAirport;
    
    @JsonProperty("destinationAirport")
    private String destinationAirport;
    
    @JsonProperty("departureTime")
    private LocalDateTime departureTime;
    
    @JsonProperty("arrivalTime")
    private LocalDateTime arrivalTime;
    
    @JsonProperty("status")
    private FlightStatus status;
    
    @JsonProperty("aircraft")
    private String aircraft;
    
    @JsonProperty("gate")
    private String gate;
    
    @JsonProperty("terminal")
    private String terminal;
    
    @JsonProperty("passengerCount")
    private int passengerCount;

    public Flight() {}

    public Flight(String flightNumber, String airline, String originAirport, 
                  String destinationAirport, LocalDateTime departureTime, 
                  LocalDateTime arrivalTime, FlightStatus status, String aircraft) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.originAirport = originAirport;
        this.destinationAirport = destinationAirport;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.status = status;
        this.aircraft = aircraft;
    }

    /**
     * Determines if this flight is inbound to the specified airport
     */
    public boolean isInbound(String airportCode) {
        return destinationAirport != null && destinationAirport.equals(airportCode);
    }

    /**
     * Determines if this flight is outbound from the specified airport
     */
    public boolean isOutbound(String airportCode) {
        return originAirport != null && originAirport.equals(airportCode);
    }

    /**
     * Gets the flight direction relative to the specified airport
     */
    public FlightDirection getDirection(String airportCode) {
        if (isInbound(airportCode)) {
            return FlightDirection.INBOUND;
        } else if (isOutbound(airportCode)) {
            return FlightDirection.OUTBOUND;
        } else {
            return FlightDirection.TRANSIT;
        }
    }

    // Getters and Setters
    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public String getOriginAirport() {
        return originAirport;
    }

    public void setOriginAirport(String originAirport) {
        this.originAirport = originAirport;
    }

    public String getDestinationAirport() {
        return destinationAirport;
    }

    public void setDestinationAirport(String destinationAirport) {
        this.destinationAirport = destinationAirport;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    public String getAircraft() {
        return aircraft;
    }

    public void setAircraft(String aircraft) {
        this.aircraft = aircraft;
    }

    public String getGate() {
        return gate;
    }

    public void setGate(String gate) {
        this.gate = gate;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Objects.equals(flightNumber, flight.flightNumber) &&
               Objects.equals(departureTime, flight.departureTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightNumber, departureTime);
    }

    @Override
    public String toString() {
        return "Flight{" +
                "flightNumber='" + flightNumber + '\'' +
                ", airline='" + airline + '\'' +
                ", originAirport='" + originAirport + '\'' +
                ", destinationAirport='" + destinationAirport + '\'' +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                ", status=" + status +
                ", aircraft='" + aircraft + '\'' +
                ", gate='" + gate + '\'' +
                ", terminal='" + terminal + '\'' +
                ", passengerCount=" + passengerCount +
                '}';
    }
}