<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="org.bson.Document" %>
<%@ page import="org.bson.types.Decimal128" %>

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
                List<Document> prodotti =
                    (List<Document>) request.getAttribute("prodotti");

                for (Document prodotto : prodotti) {

                    Decimal128 prezzo =
                        prodotto.get("prezzo", Decimal128.class);
            %>

            <tr>
                <td><%= prodotto.get("id") %></td>
                <td><%= prodotto.getString("nome") %></td>
                <td><%= prodotto.getString("categoria") %></td>
                <td><%= prezzo.bigDecimalValue().toPlainString() %> €</td>
                <td><%= prodotto.getString("disponibilita") %></td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin/modifica-prodotto"
                          method="get">

                        <input type="hidden"
                               name="id"
                               value="<%= prodotto.get("id") %>">

                        <button type="submit" class="secondario">Modifica</button>
                    </form>
                    <form action="${pageContext.request.contextPath}/admin/elimina-prodotto"
                          method="post">

                        <input type="hidden"
                               name="id"
                               value="<%= prodotto.get("id") %>">

                        <button type="submit">Elimina</button>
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