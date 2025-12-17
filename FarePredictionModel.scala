package com.ridefareestimator

import org.apache.spark.sql.SparkSession
import org.apache.spark.ml.feature.{VectorAssembler, StandardScaler}
import org.apache.spark.ml.regression.{LinearRegression, LinearRegressionModel}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.DataFrame

class FarePredictionModel {
  
  private var model: Option[LinearRegressionModel] = None
  private var scaler: Option[StandardScaler] = None
  
  def train(spark: SparkSession, dataPath: String): Unit = {
    println("Training fare prediction model...")
    
    // Load data
    val df = spark.read
      .option("header", "true")
      .option("inferSchema", "true")
      .csv(dataPath)
    
    // Feature engineering
    val dfWithFeatures = df
      .withColumn("hour", hour(col("pickup_datetime")))
      .withColumn("day_of_week", dayofweek(col("pickup_datetime")))
      .withColumn("distance_lat", org.apache.spark.sql.functions.abs(col("dropoff_latitude") - col("pickup_latitude")))
      .withColumn("distance_lon", org.apache.spark.sql.functions.abs(col("dropoff_longitude") - col("pickup_longitude")))
      .withColumn("euclidean_distance", 
        org.apache.spark.sql.functions.sqrt(org.apache.spark.sql.functions.pow(col("distance_lat"), 2) + org.apache.spark.sql.functions.pow(col("distance_lon"), 2)))
    
    // Prepare features
    val featureCols = Array(
      "pickup_longitude", "pickup_latitude",
      "dropoff_longitude", "dropoff_latitude",
      "passenger_count", "trip_distance",
      "hour", "day_of_week", "euclidean_distance"
    )
    
    val assembler = new VectorAssembler()
      .setInputCols(featureCols)
      .setOutputCol("features_raw")
    
    val assembledData = assembler.transform(dfWithFeatures)
    
    // Scale features
    val scaler = new StandardScaler()
      .setInputCol("features_raw")
      .setOutputCol("features")
      .setWithStd(true)
      .setWithMean(true)
    
    val scalerModel = scaler.fit(assembledData)
    val scaledData = scalerModel.transform(assembledData)
    
    // Train model
    val lr = new LinearRegression()
      .setLabelCol("fare_amount")
      .setFeaturesCol("features")
      .setMaxIter(100)
      .setRegParam(0.01)
    
    val trainedModel = lr.fit(scaledData)
    
    model = Some(trainedModel)
    
    // Print model statistics
    val trainingSummary = trainedModel.summary
    println(s"RMSE: ${trainingSummary.rootMeanSquaredError}")
    println(s"R2: ${trainingSummary.r2}")
    println(s"Model trained successfully!")
  }
  
  def predict(
    spark: SparkSession,
    pickupLon: Double,
    pickupLat: Double,
    dropoffLon: Double,
    dropoffLat: Double,
    passengerCount: Int,
    tripDistance: Double,
    hour: Int,
    dayOfWeek: Int
  ): PredictionResult = {
    
    if (model.isEmpty) {
      throw new Exception("Model not trained yet!")
    }
    
    import spark.implicits._
    
    // Calculate features
    val distanceLat = math.abs(dropoffLat - pickupLat)
    val distanceLon = math.abs(dropoffLon - pickupLon)
    val euclideanDistance = math.sqrt(math.pow(distanceLat, 2) + math.pow(distanceLon, 2))
    
    // Create DataFrame
    val inputData = Seq(
      (pickupLon, pickupLat, dropoffLon, dropoffLat, passengerCount, 
       tripDistance, hour, dayOfWeek, euclideanDistance)
    ).toDF(
      "pickup_longitude", "pickup_latitude",
      "dropoff_longitude", "dropoff_latitude",
      "passenger_count", "trip_distance",
      "hour", "day_of_week", "euclidean_distance"
    )
    
    // Assemble features
    val featureCols = Array(
      "pickup_longitude", "pickup_latitude",
      "dropoff_longitude", "dropoff_latitude",
      "passenger_count", "trip_distance",
      "hour", "day_of_week", "euclidean_distance"
    )
    
    val assembler = new VectorAssembler()
      .setInputCols(featureCols)
      .setOutputCol("features_raw")
    
    val assembledData = assembler.transform(inputData)
    
    // Scale features
    val scaler = new StandardScaler()
      .setInputCol("features_raw")
      .setOutputCol("features")
      .setWithStd(true)
      .setWithMean(true)
    
    val scalerModel = scaler.fit(assembledData)
    val scaledData = scalerModel.transform(assembledData)
    
    // Make prediction
    val prediction = model.get.transform(scaledData)
    val predictedFare = prediction.select("prediction").first().getDouble(0)
    
    // Calculate breakdown
    val baseFare = 2.5
    val distanceFare = tripDistance * 2.5
    val timeFare = if (hour >= 6 && hour <= 20) 0.5 else 1.0
    val surgeMultiplier = if (dayOfWeek == 1 || dayOfWeek == 7) 1.2 else 1.0
    
    PredictionResult(
      predictedFare = math.max(predictedFare, 0),
      baseFare = baseFare,
      distanceFare = distanceFare,
      timeFare = timeFare,
      surgeMultiplier = surgeMultiplier,
      tripDistance = tripDistance
    )
  }
}

case class PredictionResult(
  predictedFare: Double,
  baseFare: Double,
  distanceFare: Double,
  timeFare: Double,
  surgeMultiplier: Double,
  tripDistance: Double
)
