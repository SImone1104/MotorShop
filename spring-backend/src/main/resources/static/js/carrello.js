/* ==========================================================================
   MotorShop - Logica Carrello (carrello.js)
   ========================================================================== */

// Array globale per memorizzare gli elementi del carrello in memoria
let articoliCarrello = [];

$(document).ready(function() {
    caricaCarrelloXML();

    // Evento sul pulsante di checkout
    $('#btnCheckout').on('click', function() {

        const controlli = $('#cartContainer :input, #btnCheckout');

        controlli.prop('disabled', true);

        $('#btnCheckout').text('Invio ordine...');

        // Costruisce le coppie ID prodotto e prezzo visualizzato
        const prezziVisti = {};

        articoliCarrello.forEach(function(articolo) {

            prezziVisti[articolo.id] = articolo.prezzoUnitario;
        });

        $.ajax({

            type: "POST",
            url: "/ordini/checkout",

            contentType: "application/json",
            data: JSON.stringify(prezziVisti),

            success: function(id) {

                window.location.replace("/ordini/conferma/" + id);
            },

            error: function(xhr) {

                controlli.prop('disabled', false);

                $('#btnCheckout').text("Procedi all'ordine");

                if (xhr.status === 409) {

                    alert(xhr.responseText);

                    // Ricarica il carrello con i prezzi aggiornati
                    window.location.reload();

                } else if (xhr.status === 502) {

                    alert(xhr.responseText);

                } else {

                    alert("Conferma non ricevuta. Controlla il carrello.");
                }
            }
        });
    });
});

/**
 * 1. Richiesta AJAX in jQuery per caricare carrello.xml (Requisito 4.2)
 */
function caricaCarrelloXML() {
    $.ajax({
        type: "GET",
        url: "/carrello",
        dataType: "xml",
        success: function(xml) {
            articoliCarrello = [];

            // 2. Individua gli elementi <elemento> dell'XML ed estrae i dati
            $(xml).find('elemento').each(function() {
                const $el = $(this);
                articoliCarrello.push({
                    id: $el.find('idProdotto').text().trim(),
                    nome: $el.find('nome').text().trim(),
                    prezzoUnitario: parseFloat($el.find('prezzoUnitario').text().trim()) || 0,
                    quantita: parseInt($el.find('quantita').text().trim()) || 1,
                    immagine: $el.find('immagine').text().trim()
                });
            });
            $('#loadingCart').hide();
            // 3. Genera l'HTML e calcola i totali
            renderCarrello();
        },
        error: function(xhr, status, error) {

            console.error("Errore caricamento carrello:", error);

            $('#loadingCart').text("Impossibile caricare il carrello.");
        }
    });
}

/**
 * Renderizza le schede prodotti nel DOM e aggiorna il riepilogo
 */
function renderCarrello() {
    const $container = $('#cartContainer');
    const $emptyCart = $('#emptyCart');

    $container.empty();

    if (articoliCarrello.length === 0) {
        $('.cart-layout').hide();
        $emptyCart.show();
        return;
    }

    $('.cart-layout').show();
    $emptyCart.hide();

    let totaleComplessivo = 0;
    let totaleQuantitaProdotti = 0;

    // Ciclo su ciascun articolo per la generazione dinamica (Requisito 4.2 - punto 3 e 4)
    articoliCarrello.forEach(function(item, index) {
        // Calcolo totale parziale del singolo elemento
        const totaleParziale = item.prezzoUnitario * item.quantita;
        totaleComplessivo += totaleParziale;
        totaleQuantitaProdotti += item.quantita;

        const cartHtml = `
            <article class="cart-product" data-id="${item.id}">
                <img src="${item.immagine}" alt="${item.nome}">
                <div class="cart-product-info">
                    <h3>${item.nome}</h3>
                    <p class="price-info">Prezzo unitario: €${item.prezzoUnitario.toFixed(2)}</p>
                    <p class="subtotal-info">Totale parziale: <strong id="subtotal-${index}">€${totaleParziale.toFixed(2)}</strong></p>
                </div>
                
                <!-- Controlli Modifica Quantità (Requisito 4.3) -->
                <div class="quantity">
                    <button type="button" class="btn btn-secondary" onclick="modificaQuantita(${index}, -1)">-</button>
                    <input type="number" id="qty-input-${index}" value="${item.quantita}" min="1" onchange="impostaQuantita(${index}, this.value)">
                    <button type="button" class="btn btn-secondary" onclick="modificaQuantita(${index}, 1)">+</button>
                </div>

                <!-- Pulsante Rimozione Prodotto (Requisito 4.4) -->
                <button type="button" class="btn" style="margin-left: 15px; background-color: #dc2626;" onclick="rimuoviProdotto(${index})">
                    Rimuovi
                </button>
            </article>
        `;

        $container.append(cartHtml);
    });

    // 5. Calcola e aggiorna il totale complessivo a schermo (Requisito 4.2 - punto 5)
    $('#summaryTotalCount').text(totaleQuantitaProdotti);
    $('#summaryGrandTotal').text("€" + totaleComplessivo.toFixed(2));
}

/**
 * Modifica la quantità tramite pulsanti + e - (Requisito 4.3)
 */
function modificaQuantita(index, variazione) {

    const nuova = articoliCarrello[index].quantita + variazione;

    if (nuova >= 1) {
        impostaQuantita(index, nuova);
    }
}

/**
 * Imposta la quantità direttamente dal campo di input numerico (Requisito 4.3)
 */
function impostaQuantita(index, valore) {

    const prodotto = articoliCarrello[index];
    const quantita = Number(valore);

    if (!Number.isInteger(quantita) || quantita < 1) {

        alert("Inserisci una quantità intera maggiore di zero.");
        renderCarrello();
        return;
    }

    const parametri = $.param({
        id: prodotto.id,
        quantita: quantita
    });

    aggiornaCarrello("PUT", "/carrello/modifica?" + parametri,
        function() {

            prodotto.quantita = quantita;

            alert("Quantità aggiornata a " + quantita + ".");
        }
    );
}

/**
 * Rimuove un prodotto dal carrello (Requisito 4.4)
 */
function rimuoviProdotto(index) {

    const prodotto = articoliCarrello[index];

    const parametri = $.param({
        id: prodotto.id
    });

    aggiornaCarrello("DELETE", "/carrello/rimuovi?" + parametri,
        function() {

            articoliCarrello.splice(index, 1);

            alert(prodotto.nome + " rimosso dal carrello.");
        }
    );
}
function aggiornaCarrello(metodo, url, alSuccesso) {

    // Evita modifiche contemporanee durante la richiesta
    $('#cartContainer :input, #btnCheckout').prop('disabled', true);

    $.ajax({
        type: metodo,
        url: url,

        success: alSuccesso,

        error: function(xhr) {

            if (xhr.status === 409) {
                alert("Prodotto esaurito. Non puoi aumentare la quantità.");

            } else if (xhr.status === 404) {
                alert("Prodotto non trovato. Ricarica il carrello.");

            } else {
                alert("Impossibile aggiornare il carrello. Riprova.");
            }
        },

        complete: function() {

            renderCarrello();

            $('#btnCheckout').prop('disabled', false);
        }
    });
}