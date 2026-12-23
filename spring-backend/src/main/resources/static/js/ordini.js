
// Recupera il numero di articoli all'apertura della pagina
$.get("/carrello/quantita", function(totale) {
    $("#cartCount").text(totale);
});

$(".btn-dettagli").on("click", function () {

    const pulsante = $(this);
    const id = pulsante.attr("data-id");

    // Recupera la riga nascosta dell'ordine
    const riga = pulsante.closest("tr").next(".dettagli-ordine");
    const cella = riga.find("td");

    // Nasconde i dettagli se già visibili
    if (!riga.prop("hidden")) {

        riga.prop("hidden", true);
        pulsante.text("Visualizza dettagli");

        return;
    }

    // Mostra la riga dei dettagli
    riga.prop("hidden", false);
    pulsante.text("Nascondi dettagli");

    cella.text("Caricamento...");

    $.ajax({

        type: "GET",
        url: "/ordini/" + id + "/dettagli",
        dataType: "xml",

        success: function (xml) {

            cella.empty();

            $(xml).find("elemento").each(function () {

                const idProdotto = $(this).find("idProdotto").text().trim();
                const nome = $(this).find("nome").text();
                const prezzo = $(this).find("prezzoUnitario").text();
                const quantita = $(this).find("quantita").text();
                const immagine = $(this).find("immagine").text();

                // Crea la scheda del prodotto
                const articolo = $("<article>")
                    .addClass("cart-product");

                $("<img>")
                    .attr({src: immagine, alt: nome})
                    .appendTo(articolo);

                const info = $("<div>")
                    .addClass("cart-product-info");

                $("<h3>").text(nome).appendTo(info);

                $("<p>")
                    .text("Prezzo unitario: " + prezzo + " €")
                    .appendTo(info);

                $("<p>")
                    .text("Quantità: " + quantita)
                    .appendTo(info);

                // Crea il pulsante per aggiungere nuovamente il prodotto
                const aggiungi = $("<button>")
                    .attr("type", "button")
                    .addClass("btn")
                    .text("Aggiungi al carrello");

            // Associa l'evento click
                aggiungi.on("click", function () {
                    aggiungiDaStorico(idProdotto, nome, aggiungi);
                });

                articolo.append(info, aggiungi);
                cella.append(articolo);
            });
        },

        error: function () {

            cella.text("Errore nel caricamento dei dettagli.");
        }
    });
    // Aggiunge un prodotto dello storico al carrello
    function aggiungiDaStorico(idProdotto, nome, pulsante) {

        pulsante.prop("disabled", true);

        $.ajax({

            type: "POST",
            url: "/carrello/aggiungi",

            data: {
                id: idProdotto
            },

            success: function (totale) {

                $("#cartCount").text(totale);

                alert(nome + " è stato aggiunto al carrello.");
            },

            error: function (xhr) {

                if (xhr.status === 404) {

                    alert("Prodotto non più presente nel catalogo.");

                } else if (xhr.status === 409) {

                    alert("Prodotto esaurito.");

                } else {

                    alert("Impossibile aggiungere il prodotto. Riprova.");
                }
            },

            complete: function () {

                pulsante.prop("disabled", false);
            }
        });
    }
});