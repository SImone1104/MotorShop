package com.example.jakartabackend;


import com.example.jakartabackend.db.MongoDBConnection;
import com.example.jakartabackend.xml.ProdottiXmlConverter;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/prodotti-xml")
public class ProdottiXmlServlet extends HttpServlet {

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

        MongoDatabase database = MongoDBConnection.getDatabase();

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

}