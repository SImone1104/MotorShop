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
import java.util.List;

@WebServlet("/prodotti-xml")
public class ProdottiXmlServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Legge la categoria dalla richiesta
        String categoria = request.getParameter("categoria");

        if (categoria == null) {
            categoria = "caschi";
        }

        List<Prodotto> prodotti;
        try {
            prodotti = servizio.trovaPerCategoria(categoria);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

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