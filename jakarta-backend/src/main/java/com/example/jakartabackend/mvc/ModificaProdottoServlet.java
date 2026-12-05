package com.example.jakartabackend.mvc;

import com.example.jakartabackend.db.MongoDBConnection;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.UpdateResult;

import org.bson.Document;
import org.bson.types.Decimal128;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/modifica-prodotto")
public class ModificaProdottoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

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
            // Cerca il prodotto tramite ID
            int id = Integer.parseInt(request.getParameter("id"));

            MongoDatabase database = MongoDBConnection.getDatabase();

            Document documento = database.getCollection("prodotti")
                    .find(new Document("id", id))
                    .first();

            if (documento == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Prodotto non trovato"
                );
                return;
            }

            // Trasferisce i dati dal documento al bean
            Prodotto prodotto = new Prodotto();

            prodotto.setId(documento.getInteger("id"));
            prodotto.setNome(documento.getString("nome"));
            prodotto.setCategoria(documento.getString("categoria"));
            prodotto.setDescrizione(documento.getString("descrizione"));

            prodotto.setPrezzo(
                    documento.get("prezzo", Decimal128.class)
                            .bigDecimalValue()
            );

            prodotto.setMarca(documento.getString("marca"));
            prodotto.setImmagine(documento.getString("immagine"));
            prodotto.setDisponibilita(
                    documento.getString("disponibilita")
            );

            // Passa il bean alla vista
            request.setAttribute("prodotto", prodotto);

            request.getRequestDispatcher(
                    "/WEB-INF/admin/modifica-prodotto.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "ID non valido"
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        // Controlla il login anche prima del salvataggio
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
            // Raccoglie i valori inviati dal form nel bean
            Prodotto prodotto = new Prodotto();

            prodotto.setId(
                    Integer.parseInt(request.getParameter("id"))
            );

            prodotto.setNome(request.getParameter("nome"));
            prodotto.setCategoria(request.getParameter("categoria"));
            prodotto.setDescrizione(request.getParameter("descrizione"));

            prodotto.setPrezzo(
                    new BigDecimal(request.getParameter("prezzo"))
            );

            prodotto.setMarca(request.getParameter("marca"));
            prodotto.setImmagine(request.getParameter("immagine"));
            prodotto.setDisponibilita(
                    request.getParameter("disponibilita")
            );

            // Prepara i campi da aggiornare
            Document dati = new Document("nome", prodotto.getNome())
                    .append("categoria", prodotto.getCategoria())
                    .append("descrizione", prodotto.getDescrizione())
                    .append("prezzo", new Decimal128(prodotto.getPrezzo()))
                    .append("marca", prodotto.getMarca())
                    .append("immagine", prodotto.getImmagine())
                    .append("disponibilita", prodotto.getDisponibilita());

            MongoDatabase database = MongoDBConnection.getDatabase();

            // Aggiorna il documento individuato dall'ID
            UpdateResult risultato = database.getCollection("prodotti")
                    .updateOne(
                            new Document("id", prodotto.getId()),
                            new Document("$set", dati)
                    );

            if (risultato.getMatchedCount() == 0) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Prodotto non trovato"
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/admin/prodotti"
            );

        } catch (NumberFormatException | ArithmeticException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "ID o prezzo non valido"
            );
        }
    }
}