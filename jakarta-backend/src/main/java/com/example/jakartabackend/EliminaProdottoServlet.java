package com.example.jakartabackend;

import com.example.jakartabackend.service.ProdottoService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;


@WebServlet("/admin/elimina-prodotto")
public class EliminaProdottoServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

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

            servizio.elimina(id);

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