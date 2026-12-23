package com.example.motorshop.service;

import com.example.motorshop.client.CatalogoClient;
import com.example.motorshop.model.Carrello;
import com.example.motorshop.repository.CarrelloRepository;
import org.springframework.stereotype.Service;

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
}