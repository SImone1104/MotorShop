package com.example.jakartabackend.mvc;

import com.example.jakartabackend.service.ProdottoService;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/modifica-prodotto")
public class ModificaProdottoServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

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

            // GET
            Prodotto prodotto = servizio.trovaPerId(id);
            if (prodotto == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Prodotto non trovato");
                return;
            }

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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null
                || !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            Prodotto prodotto = new Prodotto();
            prodotto.setId(Integer.parseInt(request.getParameter("id")));
            prodotto.setNome(request.getParameter("nome"));
            prodotto.setCategoria(request.getParameter("categoria"));
            prodotto.setDescrizione(request.getParameter("descrizione"));

            String prezzo = request.getParameter("prezzo");
            if (prezzo == null) {
                throw new IllegalArgumentException("Prezzo mancante");
            }
            prodotto.setPrezzo(new BigDecimal(prezzo));

            prodotto.setMarca(request.getParameter("marca"));
            prodotto.setImmagine(request.getParameter("immagine"));
            prodotto.setDisponibilita(request.getParameter("disponibilita"));

            if (!servizio.aggiorna(prodotto)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Prodotto non trovato");
                return;
            }

            response.sendRedirect(request.getContextPath() + "/admin/prodotti");

        } catch (IllegalArgumentException | ArithmeticException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Controlla ID, prezzo, categoria e disponibilità");
        }
    }
}