package com.example.jakartabackend;

import com.example.jakartabackend.mvc.Prodotto;
import com.example.jakartabackend.service.ProdottoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/prodotti")
public class AdminProdottiServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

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

        List<Prodotto> prodotti= servizio.trovaTutti();

        // Passa i risultati alla JSP
        request.setAttribute("prodotti", prodotti);

        request.getRequestDispatcher("/WEB-INF/admin/prodotti.jsp")
                .forward(request, response);
    }

}