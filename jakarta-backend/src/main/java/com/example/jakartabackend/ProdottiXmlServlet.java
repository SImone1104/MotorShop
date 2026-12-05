package com.example.jakartabackend;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@WebServlet("/prodotti.xml")
public class ProdottiXmlServlet extends HttpServlet {

    private MongoClient client;
    private MongoDatabase database;

    @Override
    public void init() throws ServletException {
        String percorso = System.getProperty("motorshop.config");

        Properties config = new Properties();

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

            throw new ServletException(
                    "Impossibile inizializzare MongoDB", e
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Legge la categoria dalla richiesta
        String categoria = request.getParameter("categoria");

        if (categoria == null) {
            categoria = "caschi";
        }

        // Accetta le categorie previste dallo schema XML
        if (!Arrays.asList(
                "caschi", "gomme", "abbigliamento",
                "accessori", "manutenzione"
        ).contains(categoria)) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Categoria non valida"
            );
            return;
        }

        // Legge tutti i prodotti della categoria
        List<Document> prodotti = database.getCollection("prodotti")
                .find(new Document("categoria", categoria))
                .into(new ArrayList<Document>());

        // Affida la conversione alla classe dedicata
        ProdottiXmlConverter convertitore = new ProdottiXmlConverter();

        try {
            String xml = convertitore.converti(categoria, prodotti);

            response.setContentType("application/xml;charset=UTF-8");
            response.getWriter().write(xml);

        } catch (XMLStreamException e) {
            throw new ServletException(
                    "Impossibile generare l'XML", e
            );
        }
    }

    @Override
    public void destroy() {
        if (client != null) {
            client.close();
        }
    }
}