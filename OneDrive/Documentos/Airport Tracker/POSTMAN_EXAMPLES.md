# Postman API Testing Examples for Airport Tracker

This guide provides comprehensive examples for testing the Airport Tracker REST API endpoints using Postman. The examples cover GET, POST, and PUT operations for Airports, Flights, and Passengers.

## Prerequisites

1. **Start the Application**: Run the Airport Tracker application locally
   ```bash
   mvn clean compile exec:java
   ```
   
   **Important**: The application uses dynamic port assignment if the default port (8080) is unavailable. 
   Check the server startup logs for the actual port number. Look for output like:
   ```
   Airport Tracker HTTP Server started successfully!
   Port: 57087
   API Base URL: http://localhost:57087/api
   ```

2. **Base URL**: All requests use the base URL: `http://localhost:57087/api`
   - Note: The port may vary if 8080 is unavailable. Check the server startup logs for the actual port.

3. **Content-Type**: For POST and PUT requests, set the header:
   - Key: `Content-Type`
   - Value: `application/json`

---

## Airport API Examples

### 1. GET All Airports
**Method**: GET  
**URL**: `http://localhost:57087/api/airports`  
**Description**: Retrieve all airports in the system

**Expected Response**:
```json
[
  {
    "iataCode": "LAX",
    "name": "Los Angeles International Airport",
    "city": "Los Angeles",
    "state": "CA",
    "country": "USA",
    "latitude": 33.9425,
    "longitude": -118.4081
  },
  {
    "iataCode": "JFK",
    "name": "John F. Kennedy International Airport",
    "city": "New York",
    "state": "NY",
    "country": "USA",
    "latitude": 40.6413,
    "longitude": -73.7781
  }
]
```

### 2. GET Airport by Code
**Method**: GET  
**URL**: `http://localhost:57087/api/airports/LAX`  
**Description**: Retrieve a specific airport by IATA code

**Expected Response**:
```json
{
  "iataCode": "LAX",
  "name": "Los Angeles International Airport",
  "city": "Los Angeles",
  "state": "CA",
  "country": "USA",
  "latitude": 33.9425,
  "longitude": -118.4081
}
```

### 3. POST Create New Airport
**Method**: POST  
**URL**: `http://localhost:57087/api/airports`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "iataCode": "SEA",
  "name": "Seattle-Tacoma International Airport",
  "city": "Seattle",
  "state": "WA",
  "country": "USA",
  "latitude": 47.4502,
  "longitude": -122.3088
}
```

**Expected Response**:
```json
{
  "iataCode": "SEA",
  "name": "Seattle-Tacoma International Airport",
  "city": "Seattle",
  "state": "WA",
  "country": "USA",
  "latitude": 47.4502,
  "longitude": -122.3088
}
```

### 4. PUT Update Airport
**Method**: PUT  
**URL**: `http://localhost:57087/api/airports/SEA`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "iataCode": "SEA",
  "name": "Seattle-Tacoma International Airport (Updated)",
  "city": "SeaTac",
  "state": "WA",
  "country": "USA",
  "latitude": 47.4502,
  "longitude": -122.3088
}
```

---

## Flight API Examples

### 1. GET All Flights
**Method**: GET  
**URL**: `http://localhost:57087/api/flights`  
**Description**: Retrieve all flights in the system

### 2. GET Flight by Number
**Method**: GET  
**URL**: `http://localhost:57087/api/flights/AA101`  
**Description**: Retrieve a specific flight by flight number

### 3. GET Inbound Flights
**Method**: GET  
**URL**: `http://localhost:57087/api/flights/airport/LAX/inbound`  
**Description**: Get all inbound flights to LAX airport

### 4. GET Outbound Flights
**Method**: GET  
**URL**: `http://localhost:57087/api/flights/airport/LAX/outbound`  
**Description**: Get all outbound flights from LAX airport

### 5. GET Flights by Status
**Method**: GET  
**URL**: `http://localhost:57087/api/flights/status/SCHEDULED`  
**Description**: Get all flights with SCHEDULED status

**Available Status Values**: `SCHEDULED`, `BOARDING`, `DEPARTED`, `IN_FLIGHT`, `ARRIVED`, `DELAYED`, `CANCELLED`

### 6. POST Create New Flight
**Method**: POST  
**URL**: `http://localhost:57087/api/flights`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "flightNumber": "UA555",
  "originAirport": "LAX",
  "destinationAirport": "JFK",
  "departureTime": "2024-01-15T14:30:00",
  "arrivalTime": "2024-01-15T22:45:00",
  "status": "SCHEDULED",
  "aircraftType": "Boeing 737",
  "gate": "A12"
}
```

### 7. PUT Update Flight
**Method**: PUT  
**URL**: `http://localhost:57087/api/flights/UA555`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "flightNumber": "UA555",
  "originAirport": "LAX",
  "destinationAirport": "JFK",
  "departureTime": "2024-01-15T15:00:00",
  "arrivalTime": "2024-01-15T23:15:00",
  "status": "DELAYED",
  "aircraftType": "Boeing 737",
  "gate": "A15"
}
```

### 8. PUT Update Flight Status Only
**Method**: PUT  
**URL**: `http://localhost:57087/api/flights/UA555/status`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "status": "BOARDING"
}
```

### 9. GET Airport Statistics
**Method**: GET  
**URL**: `http://localhost:57087/api/flights/airport/LAX/statistics`  
**Description**: Get traffic statistics for LAX airport

---

## Passenger API Examples

### 1. GET All Passengers
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers`  
**Description**: Retrieve all passengers in the system

### 2. GET Passenger by ID
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers/P001`  
**Description**: Retrieve a specific passenger by ID

### 3. GET Passengers by Flight
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers/flight/AA101`  
**Description**: Get all passengers on flight AA101

### 4. GET Checked-in Passengers
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers/checkedin`  
**Description**: Get all passengers who have checked in

### 5. GET Passengers by Ticket Class
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers/class/BUSINESS`  
**Description**: Get all business class passengers

**Available Ticket Classes**: `ECONOMY`, `BUSINESS`, `FIRST`

### 6. POST Create New Passenger
**Method**: POST  
**URL**: `http://localhost:57087/api/passengers`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "passengerId": "P9999",
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1985-06-15",
  "nationality": "USA",
  "passportNumber": "US123456789",
  "flightNumber": "UA555",
  "seatNumber": "12A",
  "ticketClass": "ECONOMY",
  "checkedIn": false
}
```

### 7. PUT Update Passenger
**Method**: PUT  
**URL**: `http://localhost:57087/api/passengers/P9999`  
**Headers**: `Content-Type: application/json`

**Request Body**:
```json
{
  "passengerId": "P9999",
  "firstName": "John",
  "lastName": "Smith",
  "dateOfBirth": "1985-06-15",
  "nationality": "USA",
  "passportNumber": "US123456789",
  "flightNumber": "UA555",
  "seatNumber": "12B",
  "ticketClass": "BUSINESS",
  "checkedIn": false
}
```

### 8. PUT Check-in Passenger
**Method**: PUT  
**URL**: `http://localhost:57087/api/passengers/P9999/checkin`  
**Description**: Check in a passenger (no request body needed)

### 9. DELETE Passenger
**Method**: DELETE  
**URL**: `http://localhost:57087/api/passengers/P9999`  
**Description**: Delete a passenger from the system

### 10. GET Flight Passenger Statistics
**Method**: GET  
**URL**: `http://localhost:57087/api/passengers/flight/AA101/statistics`  
**Description**: Get passenger statistics for flight AA101

**Expected Response**:
```json
{
  "flightNumber": "AA101",
  "totalPassengers": 150,
  "checkedIn": 120,
  "notCheckedIn": 30,
  "economy": 100,
  "business": 40,
  "first": 10
}
```

---

## Health Check API

### GET Health Status
**Method**: GET  
**URL**: `http://localhost:57087/api/health`  
**Description**: Check application health status

**Expected Response**:
```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:00",
  "version": "1.0.0",
  "systemInfo": {
    "javaVersion": "17.0.1",
    "osName": "Windows 11",
    "availableProcessors": 8,
    "maxMemory": "4GB"
  }
}
```

---

## Testing Tips

### 1. Setting up Postman Environment
Create a Postman environment with:
- Variable: `baseUrl`
- Value: `http://localhost:57087/api`
- Note: Update the port number based on your server startup logs

Then use `{{baseUrl}}/airports` instead of the full URL.

### 2. Common Headers
For all POST and PUT requests, add:
```
Content-Type: application/json
```

### 3. Testing Sequence
1. **Start with GET requests** to see existing data
2. **Test POST requests** to create new records
3. **Use PUT requests** to update the created records
4. **Verify changes** with GET requests

### 4. Error Testing
Try these scenarios to test error handling:
- Send invalid JSON in request body
- Use non-existent IDs in GET requests
- Send incomplete data in POST requests
- Use invalid enum values (e.g., invalid flight status)

### 5. Data Validation
- Flight numbers should be unique
- Airport IATA codes should be 3 characters
- Passenger IDs should be unique
- Dates should be in ISO format (YYYY-MM-DDTHH:mm:ss)

---

## Sample Test Collection

You can import this collection into Postman by creating a new collection and adding these requests in sequence:

1. **Setup**: GET all airports, flights, passengers
2. **Create**: POST new airport, flight, passenger
3. **Read**: GET the created records
4. **Update**: PUT updates to the records
5. **Verify**: GET to confirm updates
6. **Statistics**: GET various statistics endpoints
7. **Cleanup**: DELETE created test records

This comprehensive testing approach ensures all API endpoints work correctly and handle both valid and invalid inputs appropriately.