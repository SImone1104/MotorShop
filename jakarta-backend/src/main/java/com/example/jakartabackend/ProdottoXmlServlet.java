package com.example.jakartabackend;

import com.example.jakartabackend.mvc.Prodotto;
import com.example.jakartabackend.service.ProdottoService;
import com.example.jakartabackend.xml.ProdottiXmlConverter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.Collections;

@WebServlet("/prodotto-xml")
public class ProdottoXmlServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id")); //legge l id dalla richiesta
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Indica un ID numerico");
            return;
        }

        if (id <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "L'ID deve essere positivo");
            return;
        }

        Prodotto prodotto = servizio.trovaPerId(id);

        if (prodotto == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Prodotto non trovato");
            return;
        }

        String categoria = prodotto.getCategoria();
        ProdottiXmlConverter convertitore = new ProdottiXmlConverter();

        try {
            String xml = convertitore.converti(categoria,
                    Collections.singletonList(prodotto)); // mi converte il singolo prodotto di tipo Document in una List di Document perchè il convertitore usa quel tipo

            response.setContentType("application/xml;charset=UTF-8");
            response.getWriter().write(xml);
        } catch (XMLStreamException e) {
            throw new ServletException("Impossibile generare l'XML del prodotto", e);
        }
    }
}