# Airport Tracker System

A comprehensive Java-based airport tracking system that manages flight inbound and outbound data for 3000 passengers flying within the United States. The system includes vulnerability checks through unit test coverage and a complete CI/CD pipeline using AWS services.

## 🏗️ Architecture Overview

### System Components
- **Java Application**: Core flight tracking logic with comprehensive models and services
- **CSV Data Management**: Handles airport, flight, and passenger data in CSV format
- **AWS Infrastructure**: Scalable cloud deployment using ECS, ECR, S3, and DynamoDB
- **CI/CD Pipeline**: Automated testing, security scanning, and deployment

### Technology Stack
- **Language**: Java 17
- **Build Tool**: Maven
- **Containerization**: Docker
- **Cloud Platform**: AWS (ECS, ECR, S3, DynamoDB, CloudFormation)
- **CI/CD**: GitHub Actions
- **Testing**: JUnit 5, Mockito
- **Code Coverage**: JaCoCo
- **Security Scanning**: OWASP Dependency Check, SpotBugs, Trivy

## 📁 Project Structure

```
airport-tracker/
├── src/
│   ├── main/java/com/airporttracker/
│   │   ├── model/
│   │   │   ├── Airport.java
│   │   │   ├── Flight.java
│   │   │   ├── Passenger.java
│   │   │   ├── FlightStatus.java
│   │   │   ├── FlightDirection.java
│   │   │   └── TicketClass.java
│   │   ├── service/
│   │   │   ├── FlightTrackingService.java
│   │   │   ├── DataService.java
│   │   │   └── CsvDataService.java
│   │   └── AirportTrackerApplication.java
│   └── test/java/com/airporttracker/
│       ├── model/
│       │   ├── AirportTest.java
│       │   ├── FlightTest.java
│       │   └── PassengerTest.java
│       └── service/
│           ├── FlightTrackingServiceTest.java
│           └── CsvDataServiceTest.java
├── .github/workflows/
│   └── ci-cd.yml
├── cloudformation/
│   └── infrastructure.yml
├── scripts/
│   └── deploy.sh
├── Dockerfile
├── pom.xml
└── README.md
```

## 🚀 Features

### Core Functionality
- **Flight Management**: Track inbound and outbound flights
- **Airport Data**: Comprehensive US airport information
- **Passenger Management**: Handle 3000+ passenger records
- **Real-time Tracking**: Monitor flight status and directions
- **Data Analytics**: Airport traffic statistics and reporting

### Security & Quality
- **Unit Test Coverage**: Comprehensive test suite with JaCoCo coverage reporting
- **Vulnerability Scanning**: OWASP dependency checks and static analysis
- **Code Quality**: SpotBugs integration for bug detection
- **Container Security**: Trivy scanning for Docker images

### DevOps & Deployment
- **Automated CI/CD**: GitHub Actions pipeline
- **Infrastructure as Code**: CloudFormation templates
- **Container Orchestration**: AWS ECS with Fargate
- **Auto Scaling**: Dynamic scaling based on CPU utilization
- **Load Balancing**: Application Load Balancer with health checks

## 🛠️ Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker
- AWS CLI
- Git

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd airport-tracker
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run tests**
   ```bash
   mvn test
   ```

4. **Generate test coverage report**
   ```bash
   mvn jacoco:report
   ```
   View the report at `target/site/jacoco/index.html`

5. **Run security scans**
   ```bash
   mvn org.owasp:dependency-check-maven:check
   mvn spotbugs:check
   ```

6. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.airporttracker.AirportTrackerApplication"
   ```

### Docker Setup

1. **Build Docker image**
   ```bash
   docker build -t airport-tracker .
   ```

2. **Run container**
   ```bash
   docker run -p 8080:8080 airport-tracker
   ```

## ☁️ AWS Deployment

### Prerequisites
- AWS CLI configured with appropriate permissions
- Docker installed
- Bash shell (for deployment script)

### Infrastructure Deployment

1. **Deploy infrastructure**
   ```bash
   chmod +x scripts/deploy.sh
   ./scripts/deploy.sh deploy -e dev
   ```

2. **Validate CloudFormation template**
   ```bash
   ./scripts/deploy.sh validate
   ```

3. **Build and push Docker image**
   ```bash
   ./scripts/deploy.sh build -e dev
   ```

4. **Update ECS service**
   ```bash
   ./scripts/deploy.sh update -e dev
   ```

5. **Run smoke tests**
   ```bash
   ./scripts/deploy.sh test
   ```

### Environment Management

The system supports multiple environments:
- **dev**: Development environment
- **staging**: Staging environment for testing
- **prod**: Production environment

Example deployment to staging:
```bash
./scripts/deploy.sh deploy -e staging -r us-west-2
```

## 🔄 CI/CD Pipeline

The GitHub Actions pipeline includes:

### Test Stage
- Unit test execution
- Code coverage analysis (minimum 80% threshold)
- Security vulnerability scanning
- Static code analysis
- Test result reporting

### Build Stage
- Application compilation and packaging
- Docker image creation
- Artifact upload

### Security Scan Stage
- Trivy vulnerability scanning
- SARIF report upload to GitHub Security tab

### Deployment Stages
- **Staging**: Automatic deployment on `develop` branch
- **Production**: Automatic deployment on `main` branch
- Environment-specific configurations
- Smoke tests after deployment

### Pipeline Configuration

Required GitHub Secrets:
- `AWS_ACCESS_KEY_ID`: AWS access key
- `AWS_SECRET_ACCESS_KEY`: AWS secret key
- `SLACK_WEBHOOK_URL`: Slack notifications (optional)

## 📊 Data Management

### CSV Data Structure

**Airports CSV** (`airports.csv`):
```csv
iataCode,name,city,state,latitude,longitude,timezone
JFK,John F. Kennedy International Airport,New York,NY,40.6413,-73.7781,America/New_York
```

**Flights CSV** (`flights.csv`):
```csv
flightNumber,airline,originAirport,destinationAirport,departureTime,arrivalTime,status,aircraft,gate,terminal,passengerCount
AA101,American Airlines,JFK,LAX,2024-01-15T08:00:00,2024-01-15T11:30:00,SCHEDULED,Boeing 737,A12,1,180
```

**Passengers CSV** (`passengers.csv`):
```csv
passengerId,firstName,lastName,email,phone,dateOfBirth,nationality,passportNumber,flightNumber,seatNumber,ticketClass,checkedIn,boardingGroup
P001,John,Doe,john.doe@email.com,+1234567890,1985-05-15,US,123456789,AA101,12A,ECONOMY,true,3
```

### Data Generation

The system automatically generates:
- **50+ US airports** with realistic data
- **200+ flights** covering major routes
- **3000+ passengers** with diverse profiles

## 🧪 Testing Strategy

### Unit Tests
- **Model Tests**: Validate entity behavior and relationships
- **Service Tests**: Test business logic and data operations
- **Integration Tests**: Verify component interactions

### Coverage Requirements
- Minimum 80% line coverage
- Comprehensive edge case testing
- Null safety validation
- Error handling verification

### Security Testing
- Dependency vulnerability scanning
- Static code analysis
- Container image security scanning
- OWASP compliance checks

## 📈 Monitoring & Observability

### AWS CloudWatch Integration
- Application logs with structured logging
- Custom metrics for business KPIs
- Automated alerting on errors and performance issues
- Dashboard for real-time monitoring

### Health Checks
- Application health endpoint
- Database connectivity checks
- External service dependency validation

### Auto Scaling
- CPU-based scaling policies
- Target tracking for optimal performance
- Configurable min/max capacity

## 🔧 Configuration

### Environment Variables
- `AWS_REGION`: AWS region for services
- `S3_BUCKET_NAME`: S3 bucket for CSV data storage
- `DYNAMODB_TABLE_NAME`: DynamoDB table for flight data
- `ENVIRONMENT`: Current environment (dev/staging/prod)

### Application Properties
- Logging configuration
- Database connection settings
- AWS service endpoints
- Performance tuning parameters

## 🚨 Troubleshooting

### Common Issues

1. **Build Failures**
   - Verify Java 17 installation
   - Check Maven dependencies
   - Review test failures

2. **Deployment Issues**
   - Validate AWS credentials
   - Check CloudFormation stack status
   - Review ECS service logs

3. **Performance Issues**
   - Monitor CloudWatch metrics
   - Check auto-scaling policies
   - Review database performance

### Debugging

1. **Local Debugging**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
   ```

2. **Container Debugging**
   ```bash
   docker run -it --entrypoint /bin/sh airport-tracker
   ```

3. **AWS Logs**
   ```bash
   aws logs tail /ecs/airport-tracker-dev --follow
   ```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make changes with tests
4. Ensure all tests pass
5. Submit a pull request

### Code Standards
- Follow Java coding conventions
- Maintain test coverage above 80%
- Include comprehensive documentation
- Use meaningful commit messages

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Review the troubleshooting section
- Check AWS CloudWatch logs for runtime issues

---

**Built with ❤️ for efficient airport tracking and management**