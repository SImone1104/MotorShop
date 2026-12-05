package com.example.jakartabackend;

import com.example.jakartabackend.db.MongoDBConnection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/prodotti")
public class AdminProdottiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Recupera la sessione senza crearne una nuova
        HttpSession session = request.getSession(false);

        // Se non è autenticato, lo rimanda al login
        if (session == null
                || !Boolean.TRUE.equals(
                session.getAttribute("loggedIn"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        MongoDatabase database = MongoDBConnection.getDatabase();
        // Recupera tutti i prodotti, ordinati per ID
        List<Document> prodotti = database.getCollection("prodotti")
                .find()
                .sort(new Document("id", 1))
                .into(new ArrayList<Document>());

        // Passa i risultati alla JSP
        request.setAttribute("prodotti", prodotti);

        request.getRequestDispatcher("/WEB-INF/admin/prodotti.jsp")
                .forward(request, response);
    }

}