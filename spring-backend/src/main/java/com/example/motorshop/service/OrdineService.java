package com.example.motorshop.service;

import com.example.motorshop.client.CatalogoClient;
import com.example.motorshop.dto.ConfermaOrdine;
import com.example.motorshop.model.*;
import com.example.motorshop.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.stream.XMLStreamException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.example.motorshop.dto.RiepilogoOrdine;
import java.util.ArrayList;
import com.example.motorshop.dto.ElementoCarrello;
import java.util.Map;

import static com.example.motorshop.service.CarrelloService.UTENTE_ID;

@Service
public class OrdineService {

    private final CarrelloRepository carrello;
    private final OrdineRepository ordini;
    private final DettaglioOrdineRepository dettagli;
    private final CatalogoClient catalogo;

    public OrdineService(CarrelloRepository carrello,
                         OrdineRepository ordini,
                         DettaglioOrdineRepository dettagli,
                         CatalogoClient catalogo) {

        this.carrello = carrello;
        this.ordini = ordini;
        this.dettagli = dettagli;
        this.catalogo = catalogo;
    }

    @Transactional(rollbackFor = XMLStreamException.class,noRollbackFor = ProdottiEsauritiException.class)//Normalmente, quando lanciamo una RuntimeException, Spring esegue il rollback della transazione, annullando anche la rimozione
    public Long checkout(Map<Integer, BigDecimal> prezziVisti)
            throws XMLStreamException {

        // Recupera il carrello dell'utente
        List<Carrello> righe =
                carrello.findAllByUtenteId(UTENTE_ID);

        // Controlla che il carrello contenga prodotti
        if (righe.isEmpty()) {
            throw new CheckoutException("Il carrello è vuoto.");
        }

        // Crea il nuovo ordine
        Ordine ordine = new Ordine();
        ordine.setUtenteId(UTENTE_ID);

        BigDecimal totale = BigDecimal.ZERO;

        List<String> esauriti = new ArrayList<>();
        List<String> prezziCambiati = new ArrayList<>();

        for (Carrello riga : righe) {

            // Recupera i dati aggiornati da Jakarta
            var dati = catalogo.datiProdotto(riga.getProdottoId());

            // Rimuove automaticamente i prodotti esauriti
            if ("Esaurito".equalsIgnoreCase(dati.get("disponibilita"))) {

                carrello.delete(riga);

                esauriti.add(dati.get("nome"));

                continue;
            }

            // Controlla la disponibilità
            if (!"Disponibile".equalsIgnoreCase(
                    dati.get("disponibilita"))) {

                throw new CheckoutException(
                        "Prodotto esaurito: " + dati.get("nome")
                );
            }

            // Calcola il prezzo parziale
            BigDecimal prezzo = new BigDecimal(dati.get("prezzo")); //quello istantaneo al momento del checkout
            // Recupera il prezzo visualizzato dall'utente
            BigDecimal prezzoVisto = prezziVisti.get(riga.getProdottoId()); //quello precendente

            // Confronta il prezzo visualizzato con quello aggiornato
            if (prezzoVisto == null || prezzo.compareTo(prezzoVisto) != 0) {

                prezziCambiati.add(dati.get("nome"));

                continue;
            }

            BigDecimal subtotale = prezzo.multiply(
                    BigDecimal.valueOf(riga.getQuantita())
            );

            totale = totale.add(subtotale);

            // Crea il dettaglio dell'ordine
            DettaglioOrdine d = new DettaglioOrdine();

            d.setProdottoId(riga.getProdottoId());
            d.setNome(dati.get("nome"));
            d.setPrezzoUnitario(prezzo);
            d.setQuantita(riga.getQuantita());
            d.setImmagine(dati.get("immagine"));

            // Associa il dettaglio all'ordine
            ordine.aggiungiDettaglio(d);
        }
        String avvisoPrezzi = "";

        if (!prezziCambiati.isEmpty()) {

            avvisoPrezzi = "Prezzi cambiati per "
                    + String.join(", ", prezziCambiati) + ". ";
        }
        // Sono stati rimossi prodotti esauriti
        if (!esauriti.isEmpty()) {

            throw new ProdottiEsauritiException(
                    "Rimossi dal carrello perché esauriti: "
                            + String.join(", ", esauriti)
                            + ". " + avvisoPrezzi
                            + "Ordine non effettuato. Controlla il carrello."
            );
        }
        // Sono cambiati solamente i prezzi
        if (!prezziCambiati.isEmpty()) {

            throw new CheckoutException(
                    avvisoPrezzi + "Controlla il carrello e conferma di nuovo."
            );
        }

        // Completa l'ordine
        ordine.setDataOrdine(LocalDateTime.now());
        ordine.setTotale(totale);

        // Salva ordine e relativi dettagli
        ordini.save(ordine);
        dettagli.saveAll(ordine.getDettagli());

        // Svuota il carrello dell'utente
        carrello.deleteAll(righe);

        return ordine.getId();
    }

    // Recupera un ordine dell'utente corrente
    public Optional<ConfermaOrdine> trova(Long id) {

        return ordini.findByIdAndUtenteId(id, UTENTE_ID)
                .map(ordine -> new ConfermaOrdine(
                        ordine.getId(),
                        ordine.getTotale()
                ));
    }
    // Recupera lo storico degli ordini dell'utente corrente
    public List<RiepilogoOrdine> storico() {

        List<Ordine> ordiniUtente =
                ordini.findAllByUtenteIdOrderByDataOrdineDesc(UTENTE_ID);

        List<RiepilogoOrdine> risultato = new ArrayList<>();

        for (Ordine ordine : ordiniUtente) {

            RiepilogoOrdine riepilogo = new RiepilogoOrdine(
                    ordine.getId(),
                    ordine.getDataOrdine(),
                    ordine.getTotale()
            );

            risultato.add(riepilogo);
        }

        return risultato;
    }
    // Recupera i prodotti appartenenti a un ordine
    @Transactional(readOnly = true) //La relazione @OneToMany utilizza di default il caricamento LAZY, solo dopo ordine.get().getDettagli();
    public Optional<List<ElementoCarrello>> dettagliOrdine(Long id) {

        // Recupera l'ordine dell'utente corrente
        var ordine = ordini.findByIdAndUtenteId(id, UTENTE_ID);

        if (ordine.isEmpty()) {
            return Optional.empty();
        }

        List<ElementoCarrello> risultato = new ArrayList<>();

        // Recupera i dettagli tramite la relazione OneToMany
        for (DettaglioOrdine d : ordine.get().getDettagli()) {

            ElementoCarrello elemento = new ElementoCarrello(
                    d.getProdottoId(),
                    d.getNome(),
                    d.getPrezzoUnitario().toPlainString(),
                    d.getQuantita(),
                    d.getImmagine()
            );

            risultato.add(elemento);
        }

        return Optional.of(risultato);
    }

    // Eccezione per carrello vuoto o prodotto esaurito
    public static class CheckoutException extends RuntimeException {

        public CheckoutException(String messaggio) {
            super(messaggio);
        }
    }
    public static class ProdottiEsauritiException
            extends CheckoutException {

        public ProdottiEsauritiException(String messaggio) {
            super(messaggio);
        }
    }
}