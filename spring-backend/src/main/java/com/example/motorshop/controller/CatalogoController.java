package com.example.motorshop.controller;

import com.example.motorshop.client.CatalogoClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@RestController
public class CatalogoController {

    private final CatalogoClient client;

    public CatalogoController(CatalogoClient client) {
        this.client = client;
    }

    @GetMapping(value = "/prodotti-xml",
            produces = MediaType.APPLICATION_XML_VALUE)
    public String prodotti(@RequestParam String categoria) {

        return client.prodotti(categoria);
    }

    @GetMapping("/immagini/{categoria:caschi|gomme|abbigliamento|accessori|manutenzione}/{nome}") //espressione regolare per limitare i valori ammessi
    public ResponseEntity<byte[]> immagine(  // ResponseEntity è una classe che rappresenta una risposta http con corpo un array di byte (quindi ok pr un immagine)
            @PathVariable("categoria") String categoria, // li estrae dalla req http
            @PathVariable("nome") String nome) {

        return client.immagine(categoria, nome);
    }
    //eccezioni condivise tra i get mapping
    @ExceptionHandler(WebClientResponseException.class) //jakarta risponde con un errore
    public ResponseEntity<String> erroreRisposta(WebClientResponseException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body("Impossibile recuperare la risorsa dal catalogo.");
    }

    @ExceptionHandler({WebClientRequestException.class, IllegalStateException.class}) //jakarta è irraggiungibile
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public String erroreConnessione() {
        return "Servizio catalogo non disponibile. Riprova tra poco.";
    }
}