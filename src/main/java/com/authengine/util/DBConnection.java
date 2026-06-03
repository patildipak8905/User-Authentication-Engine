package com.authengine.util;

import org.apache.commons.dbcp2.BasicDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton JDBC connection pool using Apache DBCP2.
 *
 * Why singleton?
 *   Creating a new DB connection for every request is expensive.
 *   This class creates ONE pool at startup and reuses connections.
 *
 * How to use anywhere in the project:
 *   Connection conn = DBConnection.getConnection();
 *   // ... do your JDBC work ...
 *   conn.close(); // returns connection back to pool, does NOT close it
 */
public class DBConnection {

    private static DBConnection instance;
    private static BasicDataSource dataSource;

    // Private constructor — nobody can call new DBConnection()
    private DBConnection() {
        initDataSource();
    }

    /**
     * Returns the single instance of DBConnection.
     * Thread-safe using synchronized.
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Reads db.properties and sets up the connection pool.
     * Called only once when the singleton is first created.
     */
    private void initDataSource() {
        Properties props = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new RuntimeException(
                    "db.properties not found in src/main/resources/");
            }

            props.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties: " + e.getMessage(), e);
        }

        dataSource = new BasicDataSource();

        // Driver and URL
        dataSource.setDriverClassName(props.getProperty("db.driver"));
        dataSource.setUrl(props.getProperty("db.url"));
        dataSource.setUsername(props.getProperty("db.username"));
        dataSource.setPassword(props.getProperty("db.password"));

        // Pool settings
        dataSource.setInitialSize(
            Integer.parseInt(props.getProperty("pool.initialSize", "5")));
        dataSource.setMaxTotal(
            Integer.parseInt(props.getProperty("pool.maxTotal", "20")));
        dataSource.setMaxIdle(
            Integer.parseInt(props.getProperty("pool.maxIdle", "10")));
        dataSource.setMinIdle(
            Integer.parseInt(props.getProperty("pool.minIdle", "3")));
        dataSource.setMaxWaitMillis(
            Long.parseLong(props.getProperty("pool.maxWaitMillis", "10000")));

        // Validate connection before using it
        dataSource.setTestOnBorrow(true);
        dataSource.setValidationQuery("SELECT 1");
    }

    /**
     * Returns a live Connection from the pool.
     * Always call conn.close() when done — it returns to pool.
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Static shortcut so you don't have to write
     * DBConnection.getInstance().getConnection() every time.
     *
     * Usage:
     *   try (Connection conn = DBConnection.getConnection()) { ... }
     */
    public static Connection get() throws SQLException {
        return getInstance().getConnection();
    }

    /**
     * Safely close connection, statement, and resultset.
     * Call this in finally blocks to avoid resource leaks.
     */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    // Log but don't throw — we are already in cleanup
                    System.err.println("Error closing resource: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Returns the underlying datasource (useful for testing).
     */
    public BasicDataSource getDataSource() {
        return dataSource;
    }
}