package com.example.jakartabackend;

import com.example.jakartabackend.db.MongoDBConnection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;


@WebServlet("/admin/elimina-prodotto")
public class EliminaProdottoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        // Controlla il login
        HttpSession session = request.getSession(false);

        if (session == null
                || !Boolean.TRUE.equals(
                session.getAttribute("loggedIn"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        try {
            // Legge l'identificativo inviato dal form
            int id = Integer.parseInt(request.getParameter("id"));

            MongoDatabase database = MongoDBConnection.getDatabase();

            // Elimina il documento con quell'identificativo
            database.getCollection("prodotti")
                    .deleteOne(new Document("id", id));

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "ID non valido"
            );
            return;
        }

        // Torna all'elenco aggiornato
        response.sendRedirect(
                request.getContextPath() + "/admin/prodotti"
        );
    }

}