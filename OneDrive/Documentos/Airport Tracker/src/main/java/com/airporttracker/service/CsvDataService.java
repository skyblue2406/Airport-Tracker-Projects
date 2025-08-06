package com.airporttracker.service;

import com.airporttracker.model.*;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CSV-based implementation of DataService
 */
public class CsvDataService implements DataService {
    private static final Logger logger = LoggerFactory.getLogger(CsvDataService.class);
    
    private static final String DATA_DIR = "data";
    private static final String AIRPORTS_FILE = DATA_DIR + "/airports.csv";
    private static final String FLIGHTS_FILE = DATA_DIR + "/flights.csv";
    private static final String PASSENGERS_FILE = DATA_DIR + "/passengers.csv";
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private final Random random = new Random();
    private final Path dataDirectory;

    public CsvDataService() {
        this.dataDirectory = Paths.get("data");
        createDataDirectory();
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            logger.error("Failed to create data directory: {}", dataDirectory, e);
        }
    }
    
    /**
     * Check if all required data files exist
     */
    public boolean dataFilesExist() {
        return Files.exists(dataDirectory.resolve(AIRPORTS_FILE)) &&
               Files.exists(dataDirectory.resolve(FLIGHTS_FILE)) &&
               Files.exists(dataDirectory.resolve(PASSENGERS_FILE));
    }

    @Override
    public List<Airport> loadAirports() {
        List<Airport> airports = new ArrayList<>();
        File file = new File(AIRPORTS_FILE);
        
        if (!file.exists()) {
            logger.info("Airports file not found, generating US airports data");
            airports = generateUSAirports();
            saveAirports(airports);
            return airports;
        }
        
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> records = reader.readAll();
            
            // Skip header
            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length >= 7) {
                    Airport airport = new Airport(
                        record[0], // IATA code
                        record[1], // name
                        record[2], // city
                        record[3], // state
                        Double.parseDouble(record[4]), // latitude
                        Double.parseDouble(record[5]), // longitude
                        record[6]  // timezone
                    );
                    airports.add(airport);
                }
            }
            logger.info("Loaded {} airports from CSV", airports.size());
        } catch (IOException | CsvException e) {
            logger.error("Error loading airports from CSV", e);
        }
        
        return airports;
    }

    @Override
    public void saveAirports(List<Airport> airports) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(AIRPORTS_FILE))) {
            // Write header
            String[] header = {"IATA_Code", "Name", "City", "State", "Latitude", "Longitude", "Timezone"};
            writer.writeNext(header);
            
            // Write data
            for (Airport airport : airports) {
                String[] record = {
                    airport.getIataCode(),
                    airport.getName(),
                    airport.getCity(),
                    airport.getState(),
                    String.valueOf(airport.getLatitude()),
                    String.valueOf(airport.getLongitude()),
                    airport.getTimezone()
                };
                writer.writeNext(record);
            }
            logger.info("Saved {} airports to CSV", airports.size());
        } catch (IOException e) {
            logger.error("Error saving airports to CSV", e);
        }
    }

    @Override
    public List<Flight> loadFlights() {
        List<Flight> flights = new ArrayList<>();
        File file = new File(FLIGHTS_FILE);
        
        if (!file.exists()) {
            logger.info("Flights file not found, will generate when airports are available");
            return flights;
        }
        
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> records = reader.readAll();
            
            // Skip header
            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length >= 11) {
                    Flight flight = new Flight();
                    flight.setFlightNumber(record[0]);
                    flight.setAirline(record[1]);
                    flight.setOriginAirport(record[2]);
                    flight.setDestinationAirport(record[3]);
                    flight.setDepartureTime(LocalDateTime.parse(record[4], DATE_TIME_FORMATTER));
                    flight.setArrivalTime(LocalDateTime.parse(record[5], DATE_TIME_FORMATTER));
                    flight.setStatus(FlightStatus.valueOf(record[6]));
                    flight.setAircraft(record[7]);
                    flight.setGate(record[8]);
                    flight.setTerminal(record[9]);
                    flight.setPassengerCount(Integer.parseInt(record[10]));
                    flights.add(flight);
                }
            }
            logger.info("Loaded {} flights from CSV", flights.size());
        } catch (IOException | CsvException e) {
            logger.error("Error loading flights from CSV", e);
        }
        
        return flights;
    }

    @Override
    public void saveFlights(List<Flight> flights) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(FLIGHTS_FILE))) {
            // Write header
            String[] header = {"Flight_Number", "Airline", "Origin_Airport", "Destination_Airport", 
                             "Departure_Time", "Arrival_Time", "Status", "Aircraft", "Gate", "Terminal", "Passenger_Count"};
            writer.writeNext(header);
            
            // Write data
            for (Flight flight : flights) {
                String[] record = {
                    flight.getFlightNumber(),
                    flight.getAirline(),
                    flight.getOriginAirport(),
                    flight.getDestinationAirport(),
                    flight.getDepartureTime().format(DATE_TIME_FORMATTER),
                    flight.getArrivalTime().format(DATE_TIME_FORMATTER),
                    flight.getStatus().name(),
                    flight.getAircraft(),
                    flight.getGate(),
                    flight.getTerminal(),
                    String.valueOf(flight.getPassengerCount())
                };
                writer.writeNext(record);
            }
            logger.info("Saved {} flights to CSV", flights.size());
        } catch (IOException e) {
            logger.error("Error saving flights to CSV", e);
        }
    }

    @Override
    public List<Passenger> loadPassengers() {
        List<Passenger> passengers = new ArrayList<>();
        File file = new File(PASSENGERS_FILE);
        
        if (!file.exists()) {
            logger.info("Passengers file not found, will generate when flights are available");
            return passengers;
        }
        
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            List<String[]> records = reader.readAll();
            
            // Skip header
            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length >= 12) {
                    Passenger passenger = new Passenger();
                    passenger.setPassengerId(record[0]);
                    passenger.setFirstName(record[1]);
                    passenger.setLastName(record[2]);
                    passenger.setEmail(record[3]);
                    passenger.setPhoneNumber(record[4]);
                    passenger.setDateOfBirth(LocalDate.parse(record[5], DATE_FORMATTER));
                    passenger.setNationality(record[6]);
                    passenger.setPassportNumber(record[7]);
                    passenger.setFlightNumber(record[8]);
                    passenger.setSeatNumber(record[9]);
                    passenger.setTicketClass(TicketClass.valueOf(record[10]));
                    passenger.setCheckedIn(Boolean.parseBoolean(record[11]));
                    if (record.length > 12) {
                        passenger.setBoardingGroup(record[12]);
                    }
                    passengers.add(passenger);
                }
            }
            logger.info("Loaded {} passengers from CSV", passengers.size());
        } catch (IOException | CsvException e) {
            logger.error("Error loading passengers from CSV", e);
        }
        
        return passengers;
    }

    @Override
    public void savePassengers(List<Passenger> passengers) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(PASSENGERS_FILE))) {
            // Write header
            String[] header = {"Passenger_ID", "First_Name", "Last_Name", "Email", "Phone_Number", 
                             "Date_Of_Birth", "Nationality", "Passport_Number", "Flight_Number", 
                             "Seat_Number", "Ticket_Class", "Checked_In", "Boarding_Group"};
            writer.writeNext(header);
            
            // Write data
            for (Passenger passenger : passengers) {
                String[] record = {
                    passenger.getPassengerId(),
                    passenger.getFirstName(),
                    passenger.getLastName(),
                    passenger.getEmail(),
                    passenger.getPhoneNumber(),
                    passenger.getDateOfBirth().format(DATE_FORMATTER),
                    passenger.getNationality(),
                    passenger.getPassportNumber(),
                    passenger.getFlightNumber(),
                    passenger.getSeatNumber(),
                    passenger.getTicketClass().name(),
                    String.valueOf(passenger.isCheckedIn()),
                    passenger.getBoardingGroup()
                };
                writer.writeNext(record);
            }
            logger.info("Saved {} passengers to CSV", passengers.size());
        } catch (IOException e) {
            logger.error("Error saving passengers to CSV", e);
        }
    }

    @Override
    public List<Airport> generateUSAirports() {
        List<Airport> airports = Arrays.asList(
            new Airport("JFK", "John F. Kennedy International Airport", "New York", "NY", 40.6413, -73.7781, "America/New_York"),
            new Airport("LAX", "Los Angeles International Airport", "Los Angeles", "CA", 33.9425, -118.4081, "America/Los_Angeles"),
            new Airport("ORD", "O'Hare International Airport", "Chicago", "IL", 41.9742, -87.9073, "America/Chicago"),
            new Airport("DFW", "Dallas/Fort Worth International Airport", "Dallas", "TX", 32.8998, -97.0403, "America/Chicago"),
            new Airport("DEN", "Denver International Airport", "Denver", "CO", 39.8561, -104.6737, "America/Denver"),
            new Airport("SFO", "San Francisco International Airport", "San Francisco", "CA", 37.6213, -122.3790, "America/Los_Angeles"),
            new Airport("SEA", "Seattle-Tacoma International Airport", "Seattle", "WA", 47.4502, -122.3088, "America/Los_Angeles"),
            new Airport("LAS", "McCarran International Airport", "Las Vegas", "NV", 36.0840, -115.1537, "America/Los_Angeles"),
            new Airport("MCO", "Orlando International Airport", "Orlando", "FL", 28.4312, -81.3081, "America/New_York"),
            new Airport("MIA", "Miami International Airport", "Miami", "FL", 25.7959, -80.2870, "America/New_York"),
            new Airport("ATL", "Hartsfield-Jackson Atlanta International Airport", "Atlanta", "GA", 33.6407, -84.4277, "America/New_York"),
            new Airport("BOS", "Logan International Airport", "Boston", "MA", 42.3656, -71.0096, "America/New_York"),
            new Airport("MSP", "Minneapolis-Saint Paul International Airport", "Minneapolis", "MN", 44.8848, -93.2223, "America/Chicago"),
            new Airport("DTW", "Detroit Metropolitan Wayne County Airport", "Detroit", "MI", 42.2162, -83.3554, "America/New_York"),
            new Airport("PHX", "Phoenix Sky Harbor International Airport", "Phoenix", "AZ", 33.4484, -112.0740, "America/Phoenix"),
            new Airport("IAH", "George Bush Intercontinental Airport", "Houston", "TX", 29.9902, -95.3368, "America/Chicago"),
            new Airport("CLT", "Charlotte Douglas International Airport", "Charlotte", "NC", 35.2144, -80.9473, "America/New_York"),
            new Airport("PHL", "Philadelphia International Airport", "Philadelphia", "PA", 39.8744, -75.2424, "America/New_York"),
            new Airport("LGA", "LaGuardia Airport", "New York", "NY", 40.7769, -73.8740, "America/New_York"),
            new Airport("DCA", "Ronald Reagan Washington National Airport", "Washington", "DC", 38.8512, -77.0402, "America/New_York")
        );
        
        logger.info("Generated {} US airports", airports.size());
        return airports;
    }

    @Override
    public List<Flight> generateFlights(List<Airport> airports, int flightCount) {
        List<Flight> flights = new ArrayList<>();
        String[] airlines = {"American Airlines", "Delta Air Lines", "United Airlines", "Southwest Airlines", "JetBlue Airways"};
        String[] aircraft = {"Boeing 737", "Boeing 777", "Airbus A320", "Airbus A330", "Boeing 787"};
        FlightStatus[] statuses = FlightStatus.values();
        
        for (int i = 0; i < flightCount; i++) {
            Airport origin = airports.get(random.nextInt(airports.size()));
            Airport destination;
            do {
                destination = airports.get(random.nextInt(airports.size()));
            } while (destination.equals(origin));
            
            String airline = airlines[random.nextInt(airlines.length)];
            String flightNumber = airline.substring(0, 2).toUpperCase() + (1000 + random.nextInt(9000));
            
            LocalDateTime departureTime = LocalDateTime.now().plusHours(random.nextInt(48));
            LocalDateTime arrivalTime = departureTime.plusHours(1 + random.nextInt(8));
            
            Flight flight = new Flight(
                flightNumber,
                airline,
                origin.getIataCode(),
                destination.getIataCode(),
                departureTime,
                arrivalTime,
                statuses[random.nextInt(statuses.length)],
                aircraft[random.nextInt(aircraft.length)]
            );
            
            flight.setGate("A" + (1 + random.nextInt(50)));
            flight.setTerminal("T" + (1 + random.nextInt(4)));
            flight.setPassengerCount(50 + random.nextInt(300));
            
            flights.add(flight);
        }
        
        logger.info("Generated {} flights", flights.size());
        return flights;
    }

    @Override
    public List<Passenger> generatePassengers(List<Flight> flights, int passengerCount) {
        List<Passenger> passengers = new ArrayList<>();
        String[] firstNames = {"John", "Jane", "Michael", "Sarah", "David", "Emily", "Robert", "Jessica", "William", "Ashley"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez"};
        TicketClass[] ticketClasses = TicketClass.values();
        
        for (int i = 0; i < passengerCount; i++) {
            Flight flight = flights.get(random.nextInt(flights.size()));
            
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            String passengerId = "P" + String.format("%06d", i + 1);
            
            Passenger passenger = new Passenger(
                passengerId,
                firstName,
                lastName,
                firstName.toLowerCase() + "." + lastName.toLowerCase() + "@email.com",
                "+1" + String.format("%010d", 2000000000L + random.nextInt(800000000)),
                LocalDate.now().minusYears(18 + random.nextInt(50)),
                "US",
                "US" + String.format("%08d", random.nextInt(100000000)),
                flight.getFlightNumber()
            );
            
            passenger.setSeatNumber(generateSeatNumber());
            passenger.setTicketClass(ticketClasses[random.nextInt(ticketClasses.length)]);
            passenger.setCheckedIn(random.nextBoolean());
            passenger.setBoardingGroup("Group " + (1 + random.nextInt(5)));
            
            passengers.add(passenger);
        }
        
        logger.info("Generated {} passengers", passengers.size());
        return passengers;
    }
    
    private String generateSeatNumber() {
        int row = 1 + random.nextInt(50);
        char seat = (char) ('A' + random.nextInt(6));
        return row + String.valueOf(seat);
    }
}