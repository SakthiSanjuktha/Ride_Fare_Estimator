# Quick Start Guide

## Ride Fare Estimator - Uber Data Project

### Step 1: Install Prerequisites

Before running the project, you need to install:

1. **Java JDK 8 or higher**
   - Download: https://adoptium.net/
   - After installation, verify by running: `java -version`

2. **SBT (Scala Build Tool)**
   - Download: https://www.scala-sbt.org/download.html
   - After installation, verify by running: `sbt --version`

### Step 2: Download Dependencies

Open PowerShell or Command Prompt and run these commands:

```
cd "c:\Users\sanju\OneDrive\Desktop\ride project"
sbt update
```

This will download all required dependencies (Apache Spark, Scala libraries, Akka HTTP, etc.)

### Step 3: Run the Application

Simply double-click the `start.bat` file or run:

```
start.bat
```

The script will:
- Compile the Scala code
- Start the API server on port 8080
- Start Spark Web UI on port 4040
- Open both URLs in your browser

### Step 4: Access the Application

Once started, you'll have access to:

- **Web Application**: http://localhost:8080
- **Spark Web UI**: http://localhost:4040

### Step 5: Test Fare Prediction

1. The web form is pre-filled with sample data
2. Click "Calculate Fare" button
3. View the predicted fare and breakdown
4. Click "Open Spark Web UI" to see Spark jobs running

### Stopping the Application

Press `Ctrl+C` in the terminal where the application is running.

---

## Complete Commands Reference

### First Time Setup:
```powershell
cd "c:\Users\sanju\OneDrive\Desktop\ride project"
sbt update
sbt compile
```

### Start Application:
```powershell
start.bat
```

OR manually:
```powershell
sbt "runMain com.ridefareestimator.ApiServer"
```

### Build JAR (Optional):
```powershell
sbt assembly
```

---

## What to Expect

### Web Application (localhost:8080)
- Modern, responsive UI with gradient design
- Real-time Spark connection status
- Interactive fare prediction form
- Detailed fare breakdown display
- Trip information summary

### Spark Web UI (localhost:4040)
- Jobs: See all Spark jobs (model training, predictions)
- Stages: Detailed execution stages
- Storage: RDD/DataFrame caching
- Environment: Spark configuration
- Executors: Executor metrics and logs

---

## Troubleshooting

### "Java is not recognized"
- Install Java JDK from https://adoptium.net/
- Make sure Java is added to PATH

### "SBT is not recognized"
- Install SBT from https://www.scala-sbt.org/download.html
- Restart your terminal after installation

### Port 8080 or 4040 already in use
- Close any application using these ports
- Or modify the ports in `src/main/scala/com/ridefareestimator/ApiServer.scala`

### Dependencies download is slow
- This is normal for first time (downloading ~200MB of Spark libraries)
- Subsequent runs will be much faster

---

## Features Demonstration

### 1. Fare Prediction
The ML model considers:
- Trip distance
- Pickup/dropoff locations
- Time of day (morning/night surcharge)
- Day of week (weekend surge)
- Number of passengers

### 2. Spark Integration
Every prediction triggers:
- DataFrame creation
- Feature engineering
- Vector assembly
- Standard scaling
- Model inference

All visible in Spark Web UI!

### 3. API Testing
You can also test the API directly:

```powershell
# Health check
curl http://localhost:8080/api/health

# Spark status
curl http://localhost:8080/api/spark-status

# Fare prediction
curl -X POST http://localhost:8080/api/predict ^
  -H "Content-Type: application/json" ^
  -d "{\"pickup_longitude\":-73.99,\"pickup_latitude\":40.75,\"dropoff_longitude\":-73.98,\"dropoff_latitude\":40.74,\"passenger_count\":1,\"trip_distance\":2.5,\"pickup_datetime\":\"2015-01-01 12:00:00\"}"
```

---

## Project Structure Explained

```
ride project/
│
├── src/main/scala/com/ridefareestimator/
│   ├── FarePredictionModel.scala    ← ML model (training & prediction)
│   └── ApiServer.scala               ← Web server & API routes
│
├── web/
│   ├── index.html                    ← Frontend UI
│   ├── style.css                     ← Styling
│   └── script.js                     ← Frontend logic
│
├── data/
│   └── uber_trips.csv               ← Training dataset (30 records)
│
├── build.sbt                         ← Dependencies & build config
├── project/
│   ├── build.properties              ← SBT version
│   └── plugins.sbt                   ← SBT plugins
│
├── start.bat                         ← Quick start script
├── README.md                         ← Full documentation
└── QUICKSTART.md                     ← This file
```

---

## Success Indicators

You'll know everything is working when:

1. ✅ SBT successfully compiles the project
2. ✅ Console shows "Server online at http://localhost:8080/"
3. ✅ Console shows "Spark Web UI available at: http://localhost:4040"
4. ✅ Browser opens both URLs automatically
5. ✅ Web UI shows "Spark Connected" with green dot
6. ✅ Clicking "Calculate Fare" returns a prediction
7. ✅ Spark Web UI shows "Ride Fare Estimator" application

---

## Next Steps

Once the application is running:

1. Try different trip parameters
2. Observe Spark jobs in Web UI for each prediction
3. Check the "SQL" tab in Spark UI to see queries
4. Monitor executor metrics
5. Try the API endpoints with curl or Postman

Enjoy your Spark & Scala project! 🚀
