package com.airporttracker;

import com.airporttracker.model.Airport;
import com.airporttracker.model.Flight;
import com.airporttracker.model.Passenger;
import com.airporttracker.service.CsvDataService;
import com.airporttracker.service.DataService;
import com.airporttracker.service.FlightTrackingService;
import com.airporttracker.server.SimpleHttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Main application class for Airport Tracker
 */
public class AirportTrackerApplication {
    private static final Logger logger = LoggerFactory.getLogger(AirportTrackerApplication.class);
    private static final int DEFAULT_PORT = 8080;
    
    public static void main(String[] args) {
        logger.info("Starting Airport Tracker Application");
        
        try {
            // Parse command line arguments
            boolean serverMode = args.length > 0 && "--server".equals(args[0]);
            int port = 0; // Use 0 for dynamic port assignment
            for (int i = 0; i < args.length; i++) {
                if ("--port".equals(args[i]) && i + 1 < args.length) {
                    port = Integer.parseInt(args[i + 1]);
                    break;
                }
            }
            if (port == 0) {
                port = 8080; // fallback to 8080 if no port specified
            }
            
            // Initialize services
            DataService dataService = new CsvDataService();
            FlightTrackingService flightService = new FlightTrackingService(dataService);
            
            // Initialize data
            DataInitializer initializer = new DataInitializer(dataService, flightService);
            initializer.initializeData();
            
            if (serverMode) {
                // Start HTTP server
                logger.info("Starting HTTP server on port {}", port);
                SimpleHttpServer server = new SimpleHttpServer(port);
                server.start();
                
                // Add shutdown hook
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    logger.info("Shutting down server...");
                    server.stop();
                }));
                
                // Keep the application running
                logger.info("Server is running. Press Ctrl+C to stop.");
                Thread.currentThread().join();
            } else {
                // Demonstrate functionality
                demonstrateFlightTracking(flightService, dataService);
                logger.info("Airport Tracker Application completed successfully");
            }
            
        } catch (Exception e) {
            logger.error("Error running Airport Tracker Application", e);
            System.exit(1);
        }
    }
    
    private static void demonstrateFlightTracking(FlightTrackingService flightService, DataService dataService) {
        logger.info("=== Flight Tracking Demonstration ===");
        
        // Load airports to get some examples
        List<Airport> airports = dataService.loadAirports();
        if (!airports.isEmpty()) {
            Airport sampleAirport = airports.get(0);
            String airportCode = sampleAirport.getIataCode();
            
            logger.info("Analyzing traffic for airport: {} ({})", sampleAirport.getName(), airportCode);
            
            // Get inbound and outbound flights
            List<Flight> inboundFlights = flightService.getInboundFlights(airportCode);
            List<Flight> outboundFlights = flightService.getOutboundFlights(airportCode);
            
            logger.info("Inbound flights: {}", inboundFlights.size());
            logger.info("Outbound flights: {}", outboundFlights.size());
            
            // Get traffic statistics
            FlightTrackingService.AirportTrafficStats stats = flightService.getAirportTrafficStats(airportCode);
            logger.info("Airport Traffic Stats for {}: Total Flights: {}, Total Passengers: {}", 
                       airportCode, stats.getTotalFlights(), stats.getTotalPassengers());
            
            // Show some sample flights
            if (!inboundFlights.isEmpty()) {
                Flight sampleInbound = inboundFlights.get(0);
                logger.info("Sample inbound flight: {} from {} to {}", 
                           sampleInbound.getFlightNumber(), 
                           sampleInbound.getOriginAirport(), 
                           sampleInbound.getDestinationAirport());
            }
            
            if (!outboundFlights.isEmpty()) {
                Flight sampleOutbound = outboundFlights.get(0);
                logger.info("Sample outbound flight: {} from {} to {}", 
                           sampleOutbound.getFlightNumber(), 
                           sampleOutbound.getOriginAirport(), 
                           sampleOutbound.getDestinationAirport());
            }
        }
        
        // Show total statistics
        List<Flight> allFlights = flightService.getAllFlights();
        List<Passenger> allPassengers = dataService.loadPassengers();
        
        logger.info("=== Overall Statistics ===");
        logger.info("Total airports: {}", airports.size());
        logger.info("Total flights: {}", allFlights.size());
        logger.info("Total passengers: {}", allPassengers.size());
    }
    
    /**
     * Inner class for data initialization
     */
    private static class DataInitializer {
        private final DataService dataService;
        private final FlightTrackingService flightService;
        private final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
        
        public DataInitializer(DataService dataService, FlightTrackingService flightService) {
            this.dataService = dataService;
            this.flightService = flightService;
        }
        
        public void initializeData() {
            logger.info("Initializing application data...");
            
            // Generate and save airports
            List<Airport> airports = dataService.loadAirports();
            if (airports.isEmpty()) {
                airports = dataService.generateUSAirports();
                dataService.saveAirports(airports);
                logger.info("Generated and saved {} US airports", airports.size());
            }
            
            // Generate and save flights
            List<Flight> flights = dataService.loadFlights();
            if (flights.isEmpty()) {
                flights = dataService.generateFlights(airports, 500); // Generate 500 flights
                dataService.saveFlights(flights);
                logger.info("Generated and saved {} flights", flights.size());
                
                // Load flights into tracking service
                flights.forEach(flightService::addFlight);
            } else {
                // Load existing flights into tracking service
                flights.forEach(flightService::addFlight);
                logger.info("Loaded {} existing flights into tracking service", flights.size());
            }
            
            // Generate and save passengers (3000 as requested)
            List<Passenger> passengers = dataService.loadPassengers();
            if (passengers.isEmpty()) {
                passengers = dataService.generatePassengers(flights, 3000);
                dataService.savePassengers(passengers);
                logger.info("Generated and saved {} passengers", passengers.size());
            }
            
            logger.info("Data initialization completed");
        }
    }
}