package com.example.motorshop.service;

import com.example.motorshop.client.CatalogoClient;
import com.example.motorshop.model.Carrello;
import com.example.motorshop.repository.CarrelloRepository;
import org.springframework.stereotype.Service;
import com.example.motorshop.dto.ElementoCarrello;
import java.util.List;
import java.util.ArrayList;
import javax.xml.stream.XMLStreamException;

@Service
public class CarrelloService {

    private static final Long UTENTE_ID = 1L; //in seguito sostituito con quello dell'utente autenticato

    private final CarrelloRepository repository;
    private final CatalogoClient catalogo;

    public CarrelloService(CarrelloRepository repository,
                           CatalogoClient catalogo) {

        this.repository = repository;
        this.catalogo = catalogo;
    }

    public boolean aggiungi(Integer id) throws XMLStreamException {

        // Verifica la disponibilità tramite Jakarta
        if (!catalogo.disponibile(id)) {
            return false;
        }

        // Cerca il prodotto nel carrello dell'utente
        Carrello riga = repository
                .findByUtenteIdAndProdottoId(UTENTE_ID, id)
                .orElse(new Carrello());

        if (riga.getId() == null) {

            // Il prodotto non è ancora nel carrello
            riga.setUtenteId(UTENTE_ID);
            riga.setProdottoId(id);
            riga.setQuantita(1);

        } else {

            // Il prodotto è già presente
            riga.setQuantita(riga.getQuantita() + 1);
        }

        repository.save(riga);

        return true;
    }

    public int quantita() { //servirà per aggiornare il contatore presente nella navbar del frontend.

        int totale = 0;

        for (Carrello riga : repository.findAllByUtenteId(UTENTE_ID)) {
            totale += riga.getQuantita();
        }

        return totale;
    }

    public List<ElementoCarrello> visualizza()
            throws XMLStreamException {

        List<ElementoCarrello> elementi = new ArrayList<>();

        // Recupera le righe del carrello da MySQL
        for (Carrello riga : repository.findAllByUtenteId(UTENTE_ID)) {

            // Recupera i dati del prodotto da Jakarta
            var dati = catalogo.datiProdotto(riga.getProdottoId());

            // Combina le informazioni dei due servizi
            elementi.add(new ElementoCarrello(
                    riga.getProdottoId(),
                    dati.get("nome"),
                    dati.get("prezzo"),
                    riga.getQuantita(),
                    dati.get("immagine")
            ));
        }

        return elementi;
    }
    // Recupera la riga del carrello relativa al prodotto
    private Carrello trovaRiga(Integer id) {

        return repository.findByUtenteIdAndProdottoId(UTENTE_ID, id)
                .orElseThrow();//per modificare o eliminare un prodotto questo deve necessariamente essere presente nel carrello. Se manca, viene generata una NoSuchElementException
    }
    // Modifica la quantità di un prodotto
    public boolean modificaQuantita(Integer id, Integer quantita)
            throws XMLStreamException {

        Carrello riga = trovaRiga(id);

        // Verifica la disponibilità solo in caso di aumento
        if (quantita > riga.getQuantita() && !catalogo.disponibile(id)) {
            return false;
        }

        riga.setQuantita(quantita);

        repository.save(riga);

        return true;
    }
    // Rimuove un prodotto dal carrello
    public void rimuovi(Integer id) {

        Carrello riga = trovaRiga(id);

        repository.delete(riga);
    }
}