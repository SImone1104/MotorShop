package com.example.motorshop.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import javax.xml.stream.XMLStreamException;
import java.io.StringReader;
import org.springframework.util.xml.StaxUtils;
import java.util.Map;
import java.util.HashMap;

import java.time.Duration;

@Service //rende la classe disponibile alle altre il framework
public class CatalogoClient {

    private final WebClient webClient; //classe per effettuare richieste http verso altri servizi

    public CatalogoClient(WebClient.Builder builder, @Value("${catalogo.base-url}") String baseUrl) { //il builder serve a istanziare web client e la url da properties

        this.webClient = builder.baseUrl(baseUrl)
                .codecs(config -> config.defaultCodecs()
                        .maxInMemorySize(2 * 1024 * 1024)) // per le immagini per aumentare il limite del buffer in memoria
                .build(); //costruzione dell oggetto e istanza di web client
    }

    public String prodotti(String categoria) {
        return webClient.get()
                .uri(uri -> uri.path("/prodotti-xml")
                        .queryParam("categoria", categoria)
                        .build())
                .accept(MediaType.APPLICATION_XML)//Comunica a Jakarta che desideriamo ricevere XML
                .retrieve()//Prepara il recupero della risposta HTTP
                .bodyToMono(String.class)//Predispone la lettura del corpo della risposta come stringa
                .block(Duration.ofSeconds(10)); //	Avvia l'esecuzione e attende il risultato per un massimo di 10 secondi
    }

    public ResponseEntity<byte[]> immagine(String categoria, String nome) {
        return webClient.get()
                .uri("/immagini/{categoria}/{nome}", categoria, nome)
                .retrieve()
                .toEntity(byte[].class)//Per recuperare l'intera risposta HTTP
                .block(Duration.ofSeconds(10));
    }

    public String prodotto(Integer id){ //recupera il singolo prodotto per id
        return webClient.get()
                .uri(uri -> uri.path("/prodotto-xml")
                        .queryParam("id", id)
                        .build())
                .accept(MediaType.APPLICATION_XML)
                .retrieve()
                .bodyToMono(String.class)
                .block(Duration.ofSeconds(10));
    }

    public Map<String, String> datiProdotto(Integer id)
            throws XMLStreamException {

        String xml = prodotto(id);

        if (xml == null) {
            throw new XMLStreamException("Risposta vuota");
        }

        Map<String, String> dati = new HashMap<>();

        var reader = StaxUtils.createDefensiveInputFactory()
                .createXMLStreamReader(new StringReader(xml));

        try {
            while (reader.hasNext()) {

                reader.next();

                if (!reader.isStartElement()) {
                    continue;
                }

                String tag = reader.getLocalName();

                switch (tag) {
                    case "nome", "prezzo", "immagine", "disponibilita" ->
                            dati.put(tag, reader.getElementText().trim());
                }
            }

        } finally {
            reader.close();
        }

        if (dati.size() != 4) {
            throw new XMLStreamException("Dati prodotto incompleti");
        }

        return dati;
    }

    public boolean disponibile(Integer id)
            throws XMLStreamException {

        return "Disponibile".equalsIgnoreCase(
                datiProdotto(id).get("disponibilita")
        );
    }
}