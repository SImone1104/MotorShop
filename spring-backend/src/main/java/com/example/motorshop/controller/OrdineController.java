package com.example.motorshop.controller;

import com.example.motorshop.service.OrdineService;

import com.example.motorshop.xml.CarrelloXmlConverter;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Map;

import javax.xml.stream.XMLStreamException;

@Controller
@RequestMapping("/ordini")
public class OrdineController {

    private final OrdineService service;

    public OrdineController(OrdineService service) {
        this.service = service;
    }

    // Effettua il checkout
    // Effettua il checkout
    @PostMapping("/checkout")
    public ResponseEntity<Long> checkout(
            @RequestBody Map<Integer, BigDecimal> prezziVisti)
            throws XMLStreamException {

        return ResponseEntity.status(201)
                .body(service.checkout(prezziVisti));
    }

    // Visualizza la pagina di conferma
    @GetMapping("/conferma/{id}")
    public String conferma(@PathVariable("id") Long id,
                           Model model) {

        var ordine = service.trova(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND)
        );

        model.addAttribute("ordine", ordine);

        return "conferma";
    }
    // Visualizza lo storico degli ordini
    @GetMapping
    public String storico(Model model) {

        model.addAttribute("ordini", service.storico());

        return "ordini";
    }
    // Restituisce i dettagli di un ordine in formato XML
    @GetMapping(value = "/{id}/dettagli",
            produces = "application/xml")
    @ResponseBody //controller misto, capace di gestire sia il rendering lato server sia le richieste AJAX.
    public String dettagli(@PathVariable("id") Long id)
            throws XMLStreamException {

        // Recupera i prodotti appartenenti all'ordine
        var elementi = service.dettagliOrdine(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND
                ));

        // Converte i prodotti in XML
        return CarrelloXmlConverter.converti(elementi);
    }

    // Carrello vuoto o prodotto esaurito
    @ExceptionHandler(OrdineService.CheckoutException.class)
    public ResponseEntity<String> erroreCheckout(
            OrdineService.CheckoutException e) {

        return ResponseEntity.status(409)
                .body(e.getMessage());
    }

    // Prodotto eliminato dal catalogo
    @ExceptionHandler(WebClientResponseException.NotFound.class)
    public ResponseEntity<String> prodottoAssente() {

        return ResponseEntity.status(409)
                .body("Un prodotto è stato eliminato dal catalogo.");
    }

    // Problemi con Jakarta
    @ExceptionHandler({
            WebClientException.class,
            XMLStreamException.class,
            IllegalStateException.class,
            NumberFormatException.class
    })
    public ResponseEntity<String> erroreCatalogo() {

        return ResponseEntity.status(502)
                .body("Impossibile verificare il catalogo.");
    }
}