package com.airporttracker.service;

import com.airporttracker.model.Airport;
import com.airporttracker.model.Flight;
import com.airporttracker.model.Passenger;

import java.util.List;

/**
 * Interface for data operations including CSV file handling
 */
public interface DataService {
    
    // Airport operations
    List<Airport> loadAirports();
    void saveAirports(List<Airport> airports);
    
    // Flight operations
    List<Flight> loadFlights();
    void saveFlights(List<Flight> flights);
    
    // Passenger operations
    List<Passenger> loadPassengers();
    void savePassengers(List<Passenger> passengers);
    
    // Data generation
    List<Airport> generateUSAirports();
    List<Flight> generateFlights(List<Airport> airports, int flightCount);
    List<Passenger> generatePassengers(List<Flight> flights, int passengerCount);
}