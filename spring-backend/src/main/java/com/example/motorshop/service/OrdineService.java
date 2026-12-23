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

    @Transactional(rollbackFor = XMLStreamException.class) //permette di gestire queste 3 operazioni all'interno di un'unica transazione
    public Long checkout() throws XMLStreamException {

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

        for (Carrello riga : righe) {

            // Recupera i dati aggiornati da Jakarta
            var dati = catalogo.datiProdotto(riga.getProdottoId());

            // Controlla la disponibilità
            if (!"Disponibile".equalsIgnoreCase(
                    dati.get("disponibilita"))) {

                throw new CheckoutException(
                        "Prodotto esaurito: " + dati.get("nome")
                );
            }

            // Calcola il prezzo parziale
            BigDecimal prezzo = new BigDecimal(dati.get("prezzo"));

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
}