# RideNow - Ride-Sharing Application

## Project Overview
RideNow (formerly Uber Clone) is a comprehensive ride-sharing platform consisting of an Android mobile application and a promotional website. This project demonstrates the implementation of a basic ride-sharing service similar to popular platforms like Uber and Lyft.

## Components

### 1. Android Application
A Java-based Android app that provides the core functionality for both riders and drivers.

**Key Features:**
- User authentication (registration and login)
- Role selection (rider or driver)
- Ride requesting, accepting, and completing
- Location services with Google Maps integration
- Local database for storing user information, rides, and payments

**Directory:** `/app`

**Technologies:**
- Java
- Android SDK
- Room Database
- Google Maps API
- Material Design Components

For more details, see the [Android App README](app/README.md).

### 2. Website
A responsive landing page that showcases the application's features and provides information for potential users.

**Key Features:**
- Responsive design for all device sizes
- Feature showcase
- How-it-works section
- App download links
- Contact form
- Testimonials

**Directory:** `/website`

**Technologies:**
- HTML5
- CSS3
- JavaScript
- Font Awesome icons

For more details, see the [Website README](website/README.md).

## Project Structure
```
RideNow/
├── app/                  # Android application
│   ├── src/              # Source code
│   │   ├── main/         # Main source code
│   │   │   ├── java/     # Java code
│   │   │   ├── res/      # Resources
│   │   │   └── AndroidManifest.xml
│   ├── build.gradle      # App-level build configuration
│   └── README.md         # Android app documentation
├── website/              # Promotional website
│   ├── images/           # Website images
│   ├── index.html        # Main HTML file
│   ├── styles.css        # CSS styles (development)
│   ├── styles.min.css    # Minified CSS (production)
│   ├── script.js         # JavaScript (development)
│   ├── script.min.js     # Minified JavaScript (production)
│   └── README.md         # Website documentation
├── build.gradle          # Project-level build configuration
├── gradle/               # Gradle wrapper
├── .gitignore            # Git ignore file
└── README.md             # This file
```

## Getting Started

### Android App
1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or physical device

### Website
1. Navigate to the website directory
2. Install dependencies: `npm install`
3. Start the development server: `npm start`
4. Or simply open `index.html` in a web browser for static viewing

## CI/CD Pipeline

This project uses GitHub Actions for continuous integration and deployment. The following workflows are configured:

### Android Component

- **Android CI**: Builds and tests the Android app on every push and pull request
- **Android Release**: Creates signed APK and AAB when a new tag is pushed

### Web Component

- **Web CI**: Lints, validates, and tests the website on every push and pull request
- **Web Deploy**: Deploys the website to staging or production environments

### Security

- **Security Scan**: Performs dependency scanning and code analysis weekly

## Development Workflow

### Making Changes

1. Create a new branch for your feature or bugfix:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. Make your changes and commit them:
   ```bash
   git add .
   git commit -m "Add your meaningful commit message here"
   ```

3. Push your branch and create a pull request:
   ```bash
   git push origin feature/your-feature-name
   ```

4. The CI pipeline will automatically run tests on your pull request

### Creating a Release

1. Create and push a new tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

2. The Android Release workflow will automatically create a GitHub Release with the APK and AAB

3. The Web Deploy workflow will automatically deploy the website to production when the GitHub Release is published

## Required Secrets for CI/CD

To use the CI/CD pipeline, you need to configure the following secrets in your GitHub repository:

### For Android Release

- `SIGNING_KEY`: Base64-encoded Android keystore file
- `KEY_ALIAS`: Alias of the key in the keystore
- `KEY_STORE_PASSWORD`: Password for the keystore
- `KEY_PASSWORD`: Password for the key

### For Web Deploy

- `FTP_SERVER`: FTP server address
- `FTP_USERNAME`: FTP username
- `FTP_PASSWORD`: FTP password
- `FTP_SERVER_DIR`: Directory on the FTP server

## Note

This is a demonstration project and lacks some features of a production-ready application:
- The Android app uses a local database rather than a cloud backend
- Real-time location tracking and payment processing are simulated
- The website is static and doesn't have backend functionality