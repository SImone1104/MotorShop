package com.example.jakartabackend;

import com.example.jakartabackend.mvc.Prodotto;
import com.example.jakartabackend.service.ProdottoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;


@WebServlet("/admin/nuovo-prodotto")
public class NuovoProdottoServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();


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

            if (servizio.inserisci(prodotto)) {
                response.sendRedirect(request.getContextPath() + "/admin/prodotti");
                return;
            }

            request.setAttribute("errore", "Esiste già un prodotto con questo ID.");
        } catch (IllegalArgumentException | ArithmeticException e) {
            request.setAttribute("errore", "Controlla ID, prezzo, categoria e disponibilità.");
        }
        // Mostra il form con l'eventuale errore
        request.getRequestDispatcher(
                "/WEB-INF/admin/nuovo-prodotto.jsp"
        ).forward(request, response);
    }

}