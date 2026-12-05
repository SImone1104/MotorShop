<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
    <meta charset="UTF-8">
    <title>Nuovo prodotto</title>
</head>
<body>

    <h1>Inserisci un prodotto</h1>

    <p class="errore">${errore}</p>

    <form action="${pageContext.request.contextPath}/admin/nuovo-prodotto"
          method="post"
          class="scheda">

        <p>
            <label for="id">ID</label>
            <input id="id" name="id"
                   type="number" min="1" step="1" required>
        </p>

        <p>
            <label for="nome">Nome</label>
            <input id="nome" name="nome" type="text" required>
        </p>

        <p>
            <label for="categoria">Categoria</label>
            <select id="categoria" name="categoria" required>
                <option value="caschi">Caschi</option>
                <option value="gomme">Gomme</option>
                <option value="abbigliamento">Abbigliamento</option>
                <option value="accessori">Accessori</option>
                <option value="manutenzione">Manutenzione</option>
            </select>
        </p>

        <p>
            <label for="descrizione">Descrizione</label>
            <textarea id="descrizione"
                      name="descrizione"
                      required></textarea>
        </p>

        <p>
            <label for="prezzo">Prezzo</label>
            <input id="prezzo" name="prezzo"
                   type="number" min="0" step="0.01" required>
        </p>

        <p>
            <label for="marca">Marca</label>
            <input id="marca" name="marca" type="text" required>
        </p>

        <p>
            <label for="immagine">Percorso immagine</label>
            <input id="immagine" name="immagine"
                   type="text"
                   placeholder="immagini/caschi/casco-carbonio.jpg"
                   required>
        </p>

        <p>
            <label for="disponibilita">Disponibilità</label>
            <select id="disponibilita" name="disponibilita" required>
                <option value="Disponibile">Disponibile</option>
                <option value="Esaurito">Esaurito</option>
            </select>
        </p>

        <button type="submit">Salva prodotto</button>

    </form>

    <p>
        <a href="${pageContext.request.contextPath}/admin/prodotti">
            Torna all’elenco
        </a>
    </p>

</body>
</html>