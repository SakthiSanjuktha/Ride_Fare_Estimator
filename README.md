# Ride Fare Estimator for Uber Data

A complete Spark and Scala fundamentals project that predicts taxi fares using trip distance, time, and location data with Apache Spark MLlib.

## Project Overview

- **Problem Statement**: Predict taxi fares using trip distance, time, and location
- **Use Case**: Pricing algorithms for ride-sharing platforms
- **Input Format**: Uber trips dataset (CSV)
- **Expected Output**: Fare predictions with detailed breakdown

## Technology Stack

- **Backend**: Scala 2.12.15
- **Big Data Framework**: Apache Spark 3.3.0
- **Machine Learning**: Spark MLlib (Linear Regression)
- **Web Server**: Akka HTTP
- **Frontend**: HTML, CSS, JavaScript
- **Build Tool**: SBT (Scala Build Tool)

## Features

- Real-time fare prediction using machine learning
- Interactive web interface
- Integration with Spark Web UI for monitoring
- Detailed fare breakdown (base fare, distance, time, surge)
- RESTful API endpoints
- Live Spark job monitoring

## Project Structure

```
ride project/
├── src/main/scala/com/ridefareestimator/
│   ├── FarePredictionModel.scala    # ML model implementation
│   └── ApiServer.scala               # API server & routes
├── web/
│   ├── index.html                    # Frontend interface
│   ├── style.css                     # Styling
│   └── script.js                     # Frontend logic
├── data/
│   └── uber_trips.csv               # Training dataset
├── build.sbt                         # Build configuration
└── start.bat                         # Windows startup script

```

## Prerequisites

1. **Java Development Kit (JDK) 8 or higher**
   - Download from: https://adoptium.net/
   - Verify installation: `java -version`

2. **SBT (Scala Build Tool)**
   - Download from: https://www.scala-sbt.org/download.html
   - Verify installation: `sbt --version`

## Installation & Setup

1. **Navigate to project directory**:
   ```
   cd "c:\Users\sanju\OneDrive\Desktop\ride project"
   ```

2. **Download dependencies** (first time only):
   ```
   sbt update
   ```

3. **Compile the project**:
   ```
   sbt compile
   ```

## Running the Application

### Option 1: Using Startup Script (Recommended)
Double-click `start.bat` or run:
```
start.bat
```

### Option 2: Manual Start
```
sbt "runMain com.ridefareestimator.ApiServer"
```

## Accessing the Application

Once started, the application will be available at:

- **Web Application**: http://localhost:8080
- **Spark Web UI**: http://localhost:4040

The Spark Web UI shows:
- Active Jobs
- Stages
- Storage
- Environment
- Executors
- SQL queries

## API Endpoints

### 1. Predict Fare
- **Endpoint**: `POST /api/predict`
- **Content-Type**: `application/json`
- **Request Body**:
```json
{
  "pickup_longitude": -73.99389648,
  "pickup_latitude": 40.75011063,
  "dropoff_longitude": -73.98211670,
  "dropoff_latitude": 40.74470139,
  "passenger_count": 1,
  "trip_distance": 2.5,
  "pickup_datetime": "2015-01-01 12:00:00"
}
```
- **Response**:
```json
{
  "predicted_fare": 12.50,
  "fare_breakdown": {
    "base_fare": 2.50,
    "distance_fare": 6.25,
    "time_surcharge": 0.50,
    "surge_multiplier": 1.0,
    "total": 12.50
  },
  "trip_details": {
    "distance": 2.5,
    "hour": 12,
    "day_of_week": 4,
    "passenger_count": 1
  },
  "spark_ui_url": "http://localhost:4040"
}
```

### 2. Get Spark Status
- **Endpoint**: `GET /api/spark-status`
- **Response**:
```json
{
  "spark_ui_url": "http://localhost:4040",
  "application_id": "local-1234567890",
  "application_name": "Ride Fare Estimator",
  "status": "Running"
}
```

### 3. Health Check
- **Endpoint**: `GET /api/health`
- **Response**: `{"status":"healthy"}`

## Machine Learning Model

The project uses **Linear Regression** from Spark MLlib with the following features:

### Input Features:
- Pickup longitude & latitude
- Dropoff longitude & latitude
- Passenger count
- Trip distance
- Hour of day
- Day of week
- Euclidean distance between pickup and dropoff

### Feature Engineering:
- Standard scaling for normalization
- Vector assembly for feature combination
- Temporal features extraction (hour, day of week)

### Model Training:
- Algorithm: Linear Regression
- Max Iterations: 100
- Regularization Parameter: 0.01

## Dataset

The project includes a sample Uber trips dataset with 30 records containing:
- Pickup datetime
- Pickup location (longitude, latitude)
- Dropoff location (longitude, latitude)
- Passenger count
- Trip distance
- Fare amount

## How to Use the Web Interface

1. Open http://localhost:8080 in your browser
2. Enter trip details:
   - Pickup coordinates
   - Dropoff coordinates
   - Number of passengers
   - Trip distance
   - Pickup date and time
3. Click "Calculate Fare"
4. View the predicted fare with detailed breakdown
5. Click "Open Spark Web UI" to monitor Spark jobs

## Monitoring with Spark Web UI

The Spark Web UI (http://localhost:4040) provides:
- **Jobs Tab**: View completed and running jobs
- **Stages Tab**: Detailed stage execution metrics
- **Storage Tab**: RDD/DataFrame caching information
- **Environment Tab**: Spark configuration
- **Executors Tab**: Executor metrics and logs

## Troubleshooting

### Port Already in Use
If port 8080 or 4040 is already in use, you can:
1. Stop the conflicting process
2. Modify the port in `ApiServer.scala`:
   - Line 144: Change `8080` to another port
   - Line 73: Change `4040` to another port

### SBT Not Found
Install SBT from: https://www.scala-sbt.org/download.html

### Java Not Found
Install JDK from: https://adoptium.net/

### Dependencies Download Issues
Run: `sbt clean update`

## Building JAR File

To create a standalone JAR file:
```
sbt assembly
```

The JAR will be created in `target/scala-2.12/`

## Stopping the Application

Press `Ctrl+C` in the terminal or command prompt where the application is running.

## Project Highlights

- ✅ Complete Spark & Scala fundamentals implementation
- ✅ Machine Learning with MLlib
- ✅ RESTful API with Akka HTTP
- ✅ Responsive web interface
- ✅ Real-time Spark monitoring
- ✅ CORS enabled for API access
- ✅ Feature engineering and data preprocessing
- ✅ Production-ready architecture

## Author

Created as a Spark and Scala fundamentals project for ride-sharing fare prediction.

## License

This project is for educational purposes.
