package com.example.jakartabackend;

import com.example.jakartabackend.service.ProdottoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final ProdottoService servizio = new ProdottoService();

    private String adminUsername;
    private String adminPassword;

    @Override
    public void init() throws ServletException {
        String percorso = System.getProperty("motorshop.config"); //glielo abbiamo indicato nelle VM options di Tomcat, ovvero quella proprieta contiene il percorso con il file delle proprieta

        Properties config = new Properties(); //una classe java che conserva coppie key-value come quelle presenti nel file .properties

        try (InputStream input =
                     Files.newInputStream(Paths.get(percorso))) { //Input stream permette di leggere il contenuto del file nel percorso

            config.load(input); // serve a caricare il file di configurazione in config

            adminUsername = config.getProperty("admin.username");
            adminPassword = config.getProperty("admin.password");

        } catch (Exception e) {
            throw new ServletException(
                    "Impossibile leggere la configurazione del login", e
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Mostra il form di login
        request.getRequestDispatcher("/WEB-INF/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Legge le credenziali inviate dal form
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Confronta i valori ricevuti con quelli della configurazione
        boolean credenzialiCorrette =
                username != null
                        && password != null
                        && username.equals(adminUsername)
                        && password.equals(adminPassword);

        if (credenzialiCorrette) {

            HttpSession session = request.getSession();

            // Rinnova l'identificativo della sessione dopo il login
            request.changeSessionId();

            session.setAttribute("loggedIn", true);

            // Apre l'elenco amministrativo dei prodotti
            response.sendRedirect(
                    request.getContextPath() + "/admin/prodotti"
            );

            return;
        }

        // Credenziali errate: mostra nuovamente il form
        request.setAttribute(
                "errore", "Username o password errati"
        );

        request.getRequestDispatcher("/WEB-INF/login.jsp")
                .forward(request, response);
    }
}