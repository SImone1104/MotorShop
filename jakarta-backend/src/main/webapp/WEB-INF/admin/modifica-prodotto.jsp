<%@ page contentType="text/html;charset=UTF-8" %>

<jsp:useBean id="prodotto"
             type="com.example.jakartabackend.mvc.Prodotto"
             scope="request" />

<!DOCTYPE html>
<html lang="it">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
    <meta charset="UTF-8">
    <title>Modifica prodotto</title>
</head>
<body>

    <h1>Modifica prodotto</h1>

    <form action="${pageContext.request.contextPath}/admin/modifica-prodotto"
          method="post"
          class="scheda">

        <p>
            <label for="id">ID</label>
            <input id="id" name="id"
                   type="number"
                   value="${prodotto.id}"
                   readonly>
        </p>

        <p>
            <label for="nome">Nome</label>
            <input id="nome" name="nome"
                   type="text"
                   value="${prodotto.nome}"
                   required>
        </p>

        <p>
            <label for="categoria">Categoria</label>

            <select id="categoria" name="categoria" required>
                <option value="caschi"
                    ${prodotto.categoria == 'caschi' ? 'selected' : ''}>
                    Caschi
                </option>

                <option value="gomme"
                    ${prodotto.categoria == 'gomme' ? 'selected' : ''}>
                    Gomme
                </option>

                <option value="abbigliamento"
                    ${prodotto.categoria == 'abbigliamento' ? 'selected' : ''}>
                    Abbigliamento
                </option>

                <option value="accessori"
                    ${prodotto.categoria == 'accessori' ? 'selected' : ''}>
                    Accessori
                </option>

                <option value="manutenzione"
                    ${prodotto.categoria == 'manutenzione' ? 'selected' : ''}>
                    Manutenzione
                </option>
            </select>
        </p>

        <p>
            <label for="descrizione">Descrizione</label>
            <textarea id="descrizione"
                      name="descrizione"
                      required>${prodotto.descrizione}</textarea>
        </p>

        <p>
            <label for="prezzo">Prezzo</label>
            <input id="prezzo" name="prezzo"
                   type="number" min="0" step="0.01"
                   value="${prodotto.prezzo}"
                   required>
        </p>

        <p>
            <label for="marca">Marca</label>
            <input id="marca" name="marca"
                   type="text"
                   value="${prodotto.marca}"
                   required>
        </p>

        <p>
            <label for="immagine">Percorso immagine</label>
            <input id="immagine" name="immagine"
                   type="text"
                   value="${prodotto.immagine}"
                   required>
        </p>

        <p>
            <label for="disponibilita">Disponibilità</label>

            <select id="disponibilita" name="disponibilita" required>
                <option value="Disponibile"
                    ${prodotto.disponibilita == 'Disponibile' ? 'selected' : ''}>
                    Disponibile
                </option>

                <option value="Esaurito"
                    ${prodotto.disponibilita == 'Esaurito' ? 'selected' : ''}>
                    Esaurito
                </option>
            </select>
        </p>

        <button type="submit">Salva modifiche</button>

    </form>

    <p>
        <a href="${pageContext.request.contextPath}/admin/prodotti">
            Torna all’elenco
        </a>
    </p>

</body>
</html>