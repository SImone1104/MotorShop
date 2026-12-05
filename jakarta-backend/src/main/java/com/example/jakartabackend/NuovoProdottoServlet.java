package com.example.jakartabackend;

import com.example.jakartabackend.db.MongoDBConnection;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.Decimal128;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;


@WebServlet("/admin/nuovo-prodotto")
public class NuovoProdottoServlet extends HttpServlet {


    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !Boolean.TRUE.equals(
                session.getAttribute("loggedIn"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        request.getRequestDispatcher(
                "/WEB-INF/admin/nuovo-prodotto.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Controlla che l'amministratore sia autenticato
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
            // Legge e converte i parametri numerici
            int id = Integer.parseInt(request.getParameter("id"));

            Decimal128 prezzo = Decimal128.parse(
                    request.getParameter("prezzo")
            );

            // Costruisce il documento con i parametri del form
            Document prodotto = new Document("id", id)
                    .append("nome", request.getParameter("nome"))
                    .append("categoria", request.getParameter("categoria"))
                    .append("descrizione", request.getParameter("descrizione"))
                    .append("prezzo", prezzo)
                    .append("marca", request.getParameter("marca"))
                    .append("immagine", request.getParameter("immagine"))
                    .append("disponibilita",
                            request.getParameter("disponibilita"));

            // Inserisce il documento in MongoDB
            MongoDatabase database = MongoDBConnection.getDatabase();

            database.getCollection("prodotti").insertOne(prodotto);

            // Torna all'elenco aggiornato
            response.sendRedirect(
                    request.getContextPath() + "/admin/prodotti"
            );
            return;

        } catch (IllegalArgumentException | ArithmeticException e) {
            request.setAttribute(
                    "errore", "Inserisci un ID intero e un prezzo numerico valido."
            );

        } catch (MongoWriteException e) {
            if (e.getError().getCode() != 11000) { //segnala il rifiuto di scrittura a causa di duplicato per id
                throw new ServletException(e);
            }

            request.setAttribute(
                    "errore", "Esiste già un prodotto con questo ID."
            );
        }

        // Mostra il form con l'eventuale errore
        request.getRequestDispatcher(
                "/WEB-INF/admin/nuovo-prodotto.jsp"
        ).forward(request, response);
    }

}