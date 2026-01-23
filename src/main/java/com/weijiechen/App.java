package com.weijiechen;

import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.Encoders;
import java.util.Arrays;
import java.util.List;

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

            // Create a simple dataset
            List<String> data = Arrays.asList("Hello", "World", "Spark", "Java");
            Dataset<Row> df = spark.createDataset(data, Encoders.STRING()).toDF("word");

            // Perform a basic operation: count words
            long count = df.count();
            System.out.println("Number of words: " + count);

            // Show the dataset
            df.show();
        } finally {
            // Stop SparkSession
            spark.stop();
        }
    }
}
