package com.example.motorshop.controller;

import com.example.motorshop.service.CarrelloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.example.motorshop.xml.CarrelloXmlConverter;
import java.util.NoSuchElementException;

import javax.xml.stream.XMLStreamException;

@RestController
@RequestMapping("/carrello")
public class CarrelloController {

    private final CarrelloService service;

    public CarrelloController(CarrelloService service) {
        this.service = service;
    }

    // Aggiunge un prodotto al carrello
    @PostMapping("/aggiungi")
    public ResponseEntity<Integer> aggiungi(
            @RequestParam("id") Integer id)
            throws XMLStreamException {

        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        if (!service.aggiungi(id)) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.ok(service.quantita());
    }

    // Recupera il numero complessivo di articoli
    @GetMapping("/quantita")
    public int quantita() {
        return service.quantita();
    }

    @GetMapping(produces = "application/xml")
    public String visualizza() throws XMLStreamException {

        return CarrelloXmlConverter.converti(
                service.visualizza()
        );
    }

    @PutMapping("/modifica")
    public ResponseEntity<Void> modifica(
            @RequestParam("id") Integer id,
            @RequestParam("quantita") Integer quantita)
            throws XMLStreamException {

        if (id <= 0 || quantita < 1) {
            return ResponseEntity.badRequest().build();
        }

        if (!service.modificaQuantita(id, quantita)) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/rimuovi")
    public ResponseEntity<Void> rimuovi(
            @RequestParam("id") Integer id) {

        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        service.rimuovi(id);

        return ResponseEntity.noContent().build();
    }

    // Prodotto inesistente
    @ExceptionHandler({WebClientResponseException.NotFound.class, NoSuchElementException.class})
    public ResponseEntity<Void> prodottoAssente() {
        return ResponseEntity.notFound().build();
    }

    // Problemi di comunicazione con Jakarta
    @ExceptionHandler({
            WebClientException.class,
            XMLStreamException.class,
            IllegalStateException.class
    })
    public ResponseEntity<Void> erroreCatalogo() {
        return ResponseEntity.status(502).build();
    }
}