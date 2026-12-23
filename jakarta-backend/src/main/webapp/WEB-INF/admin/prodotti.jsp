<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.jakartabackend.mvc.Prodotto" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
    <meta charset="UTF-8">
    <title>Amministrazione prodotti</title>

</head>
<body>

    <h1>Amministrazione prodotti</h1>

        <div class="barra-azioni">
            <a href="${pageContext.request.contextPath}/admin/nuovo-prodotto">
                Inserisci un prodotto
            </a>

        <form action="${pageContext.request.contextPath}/logout"
              method="post">

            <button type="submit">Logout</button>

        </form>
        </div>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Categoria</th>
                <th>Prezzo</th>
                <th>Disponibilità</th>
                <th>Azioni</th>
            </tr>
        </thead>

        <tbody>
            <%
                List<Prodotto> prodotti =
                    (List<Prodotto>) request.getAttribute("prodotti");

                for (Prodotto prodotto : prodotti) {

            %>

            <tr>
                <td><%= prodotto.getId() %></td>
                <td><%= prodotto.getNome() %></td>
                <td><%= prodotto.getCategoria() %></td>
                <td><%= prodotto.getPrezzo() %> €</td>
                <td><%= prodotto.getDisponibilita() %></td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin/modifica-prodotto"
                          method="get">

                        <input type="hidden"
                               name="id"
                               value="<%= prodotto.getId() %>">

                        <button type="submit" class="secondario">Modifica</button>
                    </form>
                    <form action="${pageContext.request.contextPath}/admin/elimina-prodotto"
                          method="post">

                        <input type="hidden"
                               name="id"
                               value="<%= prodotto.getId() %>">

                        <button type="submit">Segna come esaurito</button>
                    </form>
                </td>
            </tr>

            <%
                }
            %>
        </tbody>
    </table>

</body>
</html>