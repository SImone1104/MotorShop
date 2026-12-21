package com.example.jakartabackend.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

@WebListener
public class MongoDBConnection implements ServletContextListener {

    private MongoClient client;
    private static MongoDatabase database;

    @Override
    public void contextInitialized(ServletContextEvent event) { //TomCat lo chiama all avvio dell' applicazione grazie a WebListenere e Destroyed quando si arresta

        Properties config = new Properties();
        String percorso = event.getServletContext().getInitParameter("motorshop.config");

        try (InputStream input =
                     Files.newInputStream(Paths.get(percorso))) {

            config.load(input);

            client = MongoClients.create(
                    config.getProperty("mongodb.uri")
            );

            database = client.getDatabase(
                    config.getProperty("mongodb.database")
            );

        } catch (Exception e) {
            if (client != null) {
                client.close();
            }

            throw new IllegalStateException(
                    "Impossibile inizializzare MongoDB", e
            );
        }
    }

    public static MongoDatabase getDatabase() {
        return database;
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (client != null) {
            client.close();
        }

        database = null;
    }
}