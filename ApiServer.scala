package com.ridefareestimator

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.model._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import spray.json.DefaultJsonProtocol._
import spray.json._
import ch.megard.akka.http.cors.scaladsl.CorsDirectives._
import org.apache.spark.sql.SparkSession
import scala.concurrent.{ExecutionContextExecutor, Future, Await}
import scala.concurrent.duration.Duration
import scala.io.StdIn
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ApiServer {
  
  implicit val system: ActorSystem = ActorSystem("ride-fare-api")
  implicit val executionContext: ExecutionContextExecutor = system.dispatcher
  
  // JSON protocol
  case class PredictRequest(
    pickup_city: String,
    dropoff_city: String,
    passenger_count: Int,
    pickup_datetime: String
  )
  
  case class PredictResponse(
    predicted_fare: Double,
    fare_breakdown: FareBreakdown,
    trip_details: TripDetails,
    spark_ui_url: String
  )
  
  case class FareBreakdown(
    base_fare: Double,
    distance_fare: Double,
    time_surcharge: Double,
    surge_multiplier: Double,
    total: Double
  )
  
  case class TripDetails(
    distance: Double,
    hour: Int,
    day_of_week: Int,
    passenger_count: Int
  )
  
  case class SparkStatusResponse(
    spark_ui_url: String,
    application_id: String,
    application_name: String,
    status: String
  )
  
  case class ErrorResponse(error: String)
  
  implicit val errorResponseFormat: RootJsonFormat[ErrorResponse] = jsonFormat1(ErrorResponse)
  // Tamil Nadu cities with coordinates (latitude, longitude) - Comprehensive list
  val tamilNaduCities: Map[String, (Double, Double)] = Map(
    // Major Cities
    "Chennai" -> (13.0827, 80.2707),
    "Coimbatore" -> (11.0168, 76.9558),
    "Madurai" -> (9.9252, 78.1198),
    "Tiruchirappalli" -> (10.7905, 78.7047),
    "Salem" -> (11.6643, 78.1460),
    "Tirunelveli" -> (8.7139, 77.7567),
    "Tiruppur" -> (11.1085, 77.3411),
    "Vellore" -> (12.9165, 79.1325),
    "Erode" -> (11.3410, 77.7172),
    "Thoothukkudi" -> (8.7642, 78.1348),
    "Thanjavur" -> (10.7870, 79.1378),
    "Dindigul" -> (10.3673, 77.9803),
    "Ranipet" -> (12.9249, 79.3364),
    "Sivakasi" -> (9.4523, 77.7906),
    "Karur" -> (10.9601, 78.0766),
    "Kanchipuram" -> (12.8342, 79.7036),
    "Kumbakonam" -> (10.9617, 79.3881),
    "Nagercoil" -> (8.1790, 77.4337),
    "Tiruvannamalai" -> (12.2253, 79.0747),
    "Pollachi" -> (10.6580, 77.0089),
    
    // District Headquarters
    "Ariyalur" -> (11.1401, 79.0766),
    "Chengalpattu" -> (12.6918, 79.9763),
    "Cuddalore" -> (11.7480, 79.7714),
    "Dharmapuri" -> (12.1357, 78.1582),
    "Kallakurichi" -> (11.7402, 78.9597),
    "Kanyakumari" -> (8.0883, 77.5385),
    "Krishnagiri" -> (12.5186, 78.2137),
    "Mayiladuthurai" -> (11.1025, 79.6532),
    "Nagapattinam" -> (10.7672, 79.8449),
    "Namakkal" -> (11.2189, 78.1677),
    "Nilgiris (Ooty)" -> (11.4102, 76.6950),
    "Perambalur" -> (11.2342, 78.8964),
    "Pudukkottai" -> (10.3833, 78.8000),
    "Ramanathapuram" -> (9.3639, 78.8370),
    "Sivaganga" -> (9.8433, 78.4809),
    "Tenkasi" -> (8.9600, 77.3152),
    "Theni" -> (10.0104, 77.4777),
    "Thiruvallur" -> (13.1260, 79.9094),
    "Thiruvarur" -> (10.7729, 79.6345),
    "Virudhunagar" -> (9.5881, 77.9624),
    
    // Major Towns
    "Arakkonam" -> (13.0846, 79.6719),
    "Ambur" -> (12.7925, 78.7167),
    "Arani" -> (12.6657, 79.2833),
    "Attur" -> (11.5942, 78.6011),
    "Avadi" -> (13.1067, 80.1009),
    "Bhavani" -> (11.4452, 77.6806),
    "Chidambaram" -> (11.3994, 79.6914),
    "Coonoor" -> (11.3556, 76.7959),
    "Gobichettipalayam" -> (11.4554, 77.4403),
    "Gudiyatham" -> (12.9453, 78.8736),
    "Hosur" -> (12.7409, 77.8253),
    "Kanchipuram" -> (12.8342, 79.7036),
    "Karaikudi" -> (10.0663, 78.7813),
    "Kovilpatti" -> (9.1719, 77.8695),
    "Kumarapalayam" -> (11.4454, 77.7064),
    "Kumbakonam" -> (10.9617, 79.3881),
    "Madukkarai" -> (10.9072, 76.9628),
    "Mannargudi" -> (10.6667, 79.4500),
    "Mettupalayam" -> (11.1997, 76.9397),
    "Mettur" -> (11.7892, 77.8011),
    "Neyveli" -> (11.6142, 79.4861),
    "Palani" -> (10.4500, 77.5167),
    "Palladam" -> (10.9978, 77.2833),
    "Panruti" -> (11.7747, 79.5522),
    "Rajapalayam" -> (9.4519, 77.5536),
    "Rasipuram" -> (11.4667, 78.1667),
    "Sankarankovil" -> (9.1728, 77.5444),
    "Sathyamangalam" -> (11.5050, 77.2356),
    "Tambaram" -> (12.9249, 80.1000),
    "Tenkasi" -> (8.9600, 77.3152),
    "Tiruchengode" -> (11.3786, 77.8944),
    "Tirupathur" -> (12.4961, 78.5733),
    "Tirupur" -> (11.1085, 77.3411),
    "Tindivanam" -> (12.2333, 79.6500),
    "Tiruttani" -> (13.1769, 79.6156),
    "Udumalaipettai" -> (10.5869, 77.2489),
    "Usilampatti" -> (9.9708, 77.7869),
    "Vaniyambadi" -> (12.6833, 78.6167),
    "Viluppuram" -> (11.9401, 79.4861),
    "Virudhachalam" -> (11.5117, 79.3197),
    "Walajapet" -> (12.9250, 79.3667),
    
    // Smaller Towns
    "Alandur" -> (13.0025, 80.2064),
    "Arakkonam" -> (13.0846, 79.6719),
    "Aruppukkottai" -> (9.5095, 78.0961),
    "Bodinayakanur" -> (10.0117, 77.3497),
    "Chinnamanur" -> (9.8394, 77.3828),
    "Devakottai" -> (9.9467, 78.8233),
    "Dharapuram" -> (10.7381, 77.5311),
    "Gingee" -> (12.2525, 79.4167),
    "Gudalur" -> (11.4902, 76.4983),
    "Harur" -> (12.0500, 78.4833),
    "Ilayangudi" -> (9.9167, 78.5833),
    "Jayankondam" -> (11.2167, 79.3667),
    "Kadayanallur" -> (9.0728, 77.3431),
    "Kadaladi" -> (10.4667, 79.3833),
    "Kamuthi" -> (9.4042, 78.3642),
    "Karaikkudi" -> (10.0663, 78.7813),
    "Kayathar" -> (8.9508, 77.7742),
    "Kilvelur" -> (10.7667, 79.7333),
    "Kotagiri" -> (11.4211, 76.8605),
    "Kulithalai" -> (10.9333, 78.4167),
    "Kuzhithurai" -> (8.3167, 77.1833),
    "Manapparai" -> (10.6078, 78.4308),
    "Marakkanam" -> (12.1942, 79.9553),
    "Mayiladuthurai" -> (11.1025, 79.6532),
    "Oddanchatram" -> (10.4900, 77.7525),
    "Pallapalayam" -> (11.4622, 77.6692),
    "Paramakudi" -> (9.5489, 78.5908),
    "Pattukkottai" -> (10.4242, 79.3189),
    "Pennagaram" -> (12.1333, 77.9000),
    "Perundurai" -> (11.2756, 77.5875),
    "Polur" -> (12.5167, 79.1167),
    "Radhapuram" -> (8.4478, 77.3514),
    "Sankarapuram" -> (11.9619, 78.9311),
    "Sendamangalam" -> (11.7500, 78.0167),
    "Sholingur" -> (13.1167, 79.4167),
    "Sirkali" -> (11.2353, 79.7353),
    "Sivagiri" -> (8.9567, 77.5722),
    "Srivilliputhur" -> (9.5167, 77.6333),
    "Surandai" -> (8.9742, 77.4261),
    "Suriyampalayam" -> (11.1483, 77.0528),
    "Thammampatti" -> (11.4833, 78.0167),
    "Thuraiyur" -> (11.1500, 78.6000),
    "Tirumangalam" -> (9.8208, 77.9869),
    "Tirunelveli" -> (8.7139, 77.7567),
    "Tiruvallur" -> (13.1260, 79.9094),
    "Tiruverkadu" -> (13.0667, 80.1333),
    "Tiruvottiyur" -> (13.1583, 80.3000),
    "Uthangarai" -> (12.3667, 78.0500),
    "Vasudevanallur" -> (9.2417, 77.4136),
    "Vedaranyam" -> (10.3725, 79.8511),
    "Velankanni" -> (10.6833, 79.8500),
    "Vembakkam" -> (12.9000, 79.5333),
    "Vridhachalam" -> (11.5117, 79.3197),
    "Wandiwash" -> (12.4942, 79.6050)
  )
  
  // Calculate distance between two cities in kilometers
  def calculateDistance(city1: String, city2: String): Double = {
    val (lat1, lon1) = tamilNaduCities.getOrElse(city1, (0.0, 0.0))
    val (lat2, lon2) = tamilNaduCities.getOrElse(city2, (0.0, 0.0))
    
    val R = 6371 // Earth's radius in kilometers
    val dLat = math.toRadians(lat2 - lat1)
    val dLon = math.toRadians(lon2 - lon1)
    
    val a = math.sin(dLat / 2) * math.sin(dLat / 2) +
      math.cos(math.toRadians(lat1)) * math.cos(math.toRadians(lat2)) *
      math.sin(dLon / 2) * math.sin(dLon / 2)
    
    val c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
    R * c
  }
  
  // Convert miles to kilometers
  def milesToKm(miles: Double): Double = miles * 1.60934
  
  // Calculate fare based on distance and time in rupees
  def calculateFare(distanceKm: Double, hour: Int, dayOfWeek: Int, passengerCount: Int): (Double, Double, Double, Double, Double) = {
    // Base fare in rupees
    val baseFare = 50.0
    
    // Distance-based fare: ₹15 per km
    val distanceFare = distanceKm * 15.0
    
    // Time-based surcharge
    val timeSurcharge = if (hour >= 22 || hour < 6) {
      // Night surcharge (10pm to 6am): 30% extra
      (baseFare + distanceFare) * 0.30
    } else if (hour >= 7 && hour <= 10) {
      // Morning peak (7am to 10am): 20% extra
      (baseFare + distanceFare) * 0.20
    } else if (hour >= 17 && hour <= 21) {
      // Evening peak (5pm to 9pm): 20% extra
      (baseFare + distanceFare) * 0.20
    } else {
      // Off-peak hours
      0.0
    }
    
    // Weekend surge multiplier
    val surgeMultiplier = if (dayOfWeek == 6 || dayOfWeek == 7) 1.25 else 1.0
    
    // Calculate subtotal before surge
    val subtotal = baseFare + distanceFare + timeSurcharge
    
    // Apply surge multiplier to get total
    val totalFare = subtotal * surgeMultiplier
    
    (totalFare, baseFare, distanceFare, timeSurcharge, surgeMultiplier)
  }
  
  implicit val predictRequestFormat: RootJsonFormat[PredictRequest] = jsonFormat4(PredictRequest)
  implicit val fareBreakdownFormat: RootJsonFormat[FareBreakdown] = jsonFormat5(FareBreakdown)
  implicit val tripDetailsFormat: RootJsonFormat[TripDetails] = jsonFormat4(TripDetails)
  implicit val predictResponseFormat: RootJsonFormat[PredictResponse] = jsonFormat4(PredictResponse)
  implicit val sparkStatusFormat: RootJsonFormat[SparkStatusResponse] = jsonFormat4(SparkStatusResponse)
  
  def main(args: Array[String]): Unit = {
    
    // Initialize Spark
    val spark = SparkSession.builder()
      .appName("Ride Fare Estimator")
      .master("local[*]")
      .config("spark.ui.enabled", "true")
      .config("spark.ui.port", "4041")
      .getOrCreate()
    
    spark.sparkContext.setLogLevel("WARN")
    
    // Initialize and train model
    val model = new FarePredictionModel()
    val dataPath = "data/uber_trips.csv"
    model.train(spark, dataPath)
    
    val sparkUiUrl = s"http://localhost:4041"
    
    println(s"Spark Web UI available at: $sparkUiUrl")
    
    // Define routes
    val route = cors() {
      concat(
        // Serve landing page as root
        pathSingleSlash {
          getFromFile("web/landing.html")
        },
        // Serve app page
        path("app") {
          getFromFile("web/index.html")
        },
        pathPrefix("web") {
          getFromDirectory("web")
        },
        // API endpoints
        path("api" / "predict") {
          post {
            entity(as[PredictRequest]) { request =>
              try {
                // Get coordinates for cities
                val (pickupLat, pickupLon) = tamilNaduCities.getOrElse(request.pickup_city, 
                  throw new Exception(s"Unknown city: ${request.pickup_city}"))
                val (dropoffLat, dropoffLon) = tamilNaduCities.getOrElse(request.dropoff_city,
                  throw new Exception(s"Unknown city: ${request.dropoff_city}"))
                
                // Calculate distance in kilometers
                val distanceKm = calculateDistance(request.pickup_city, request.dropoff_city)
                val distanceMiles = distanceKm / 1.60934 // Convert km to miles for model
                
                val datetime = LocalDateTime.parse(
                  request.pickup_datetime,
                  DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                )
                val hour = datetime.getHour
                val dayOfWeek = datetime.getDayOfWeek.getValue
                
                // Calculate fare using distance-based pricing
                val (totalFare, baseFare, distanceFare, timeSurcharge, surgeMultiplier) = 
                  calculateFare(distanceKm, hour, dayOfWeek, request.passenger_count)
                
                val breakdown = FareBreakdown(
                  base_fare = baseFare,
                  distance_fare = distanceFare,
                  time_surcharge = timeSurcharge,
                  surge_multiplier = surgeMultiplier,
                  total = totalFare
                )
                
                val tripDetails = TripDetails(
                  distance = distanceKm,
                  hour = hour,
                  day_of_week = dayOfWeek,
                  passenger_count = request.passenger_count
                )
                
                complete(PredictResponse(
                  predicted_fare = totalFare,
                  fare_breakdown = breakdown,
                  trip_details = tripDetails,
                  spark_ui_url = sparkUiUrl
                ))
              } catch {
                case e: Exception =>
                  complete(StatusCodes.InternalServerError, ErrorResponse(e.getMessage))
              }
            }
          }
        },
        path("api" / "spark-status") {
          get {
            complete {
              SparkStatusResponse(
                spark_ui_url = sparkUiUrl,
                application_id = spark.sparkContext.applicationId,
                application_name = spark.sparkContext.appName,
                status = "Running"
              )
            }
          }
        },
        path("api" / "health") {
          get {
            complete(HttpEntity(ContentTypes.`application/json`, """{"status":"healthy"}"""))
          }
        }
      )
    }
    
    // Start server
    val bindingFuture = Http().newServerAt("localhost", 8081).bind(route)
    
    bindingFuture.onComplete {
      case scala.util.Success(binding) =>
        println(s"Server online at http://localhost:8081/")
        println(s"Spark UI available at http://localhost:4041")
        println("Press Ctrl+C to stop...")
      case scala.util.Failure(exception) =>
        println(s"Failed to bind HTTP server: ${exception.getMessage}")
        system.terminate()
    }
    
    // Add shutdown hook
    sys.addShutdownHook {
      println("\nShutting down...")
      bindingFuture
        .flatMap(_.unbind())
        .onComplete { _ =>
          spark.stop()
          system.terminate()
        }
    }
    
    // Keep the application running indefinitely
    Await.result(system.whenTerminated, Duration.Inf)
  }
}
