package com.weijiechen;

import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import static org.apache.spark.sql.functions.*;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
        // Initialize SparkSession
        SparkSession spark = SparkSession.builder()
            .appName("Spark Java Test")
            .master("local[*]")  // Run locally with all available cores
            .getOrCreate();

        try {
            // Print Spark version
            System.out.println("Spark Version: " + spark.version());

            // Create a random DataFrame with 1000 rows
            Dataset<Row> df = spark.range(1000)
                .withColumn("uniform_dist", rand(42))      // Random double [0, 1)
                .withColumn("normal_dist", randn(42))      // Standard normal distribution
                .withColumn("category", floor(rand().multiply(10))); // Random int 0-9

            System.out.println("Random DataFrame Schema:");
            df.printSchema();

            // Perform a basic operation: calculate statistics
            System.out.println("Summary Statistics:");
            df.describe().show();

            // Show sample data
            System.out.println("Sample Data:");
            df.show(5);
        } finally {
            // Stop SparkSession
            spark.stop();
        }
    }
}
