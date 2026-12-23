package com.example.motorshop.controller;

import com.example.motorshop.service.OrdineService;

import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import javax.xml.stream.XMLStreamException;

@Controller
@RequestMapping("/ordini")
public class OrdineController {

    private final OrdineService service;

    public OrdineController(OrdineService service) {
        this.service = service;
    }

    // Effettua il checkout
    @PostMapping("/checkout")
    public ResponseEntity<Long> checkout()
            throws XMLStreamException {

        return ResponseEntity.status(201)
                .body(service.checkout());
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