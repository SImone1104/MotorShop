package com.example.jakartabackend.xml;

import  com.example.jakartabackend.mvc.Prodotto;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import java.io.StringWriter;
import java.util.List;

public class ProdottiXmlConverter {

    public String converti(String categoria, List<Prodotto> prodotti)
            throws XMLStreamException {

        StringWriter risultato = new StringWriter();

        XMLStreamWriter xml = XMLOutputFactory.newFactory()
                .createXMLStreamWriter(risultato);

        xml.writeStartDocument("UTF-8", "1.0");

        // Apre l'elemento radice e aggiunge la categoria
        xml.writeStartElement("prodotti");
        xml.writeAttribute("categoria", categoria);

        for (Prodotto prodotto : prodotti) {

            // Apre il singolo prodotto
            xml.writeStartElement("prodotto");


            // Identificativo
            xml.writeStartElement("id");
            xml.writeCharacters(String.valueOf(prodotto.getId()));
            xml.writeEndElement();


            // Nome
            xml.writeStartElement("nome");
            xml.writeCharacters(prodotto.getNome());
            xml.writeEndElement();


            // Descrizione
            xml.writeStartElement("descrizione");
            xml.writeCharacters(prodotto.getDescrizione());
            xml.writeEndElement();



            xml.writeStartElement("prezzo");
            xml.writeCharacters(prodotto.getPrezzo().toPlainString()); //anzichè to string per la notazione scientifica
            xml.writeEndElement();


            // Marca
            xml.writeStartElement("marca");
            xml.writeCharacters(prodotto.getMarca());
            xml.writeEndElement();


            // Percorso dell'immagine
            xml.writeStartElement("immagine");
            xml.writeCharacters(prodotto.getImmagine());
            xml.writeEndElement();


            // Disponibilità
            xml.writeStartElement("disponibilita");
            xml.writeCharacters(prodotto.getDisponibilita());
            xml.writeEndElement();


            // Chiude il singolo prodotto
            xml.writeEndElement();
        }

        // Chiude la radice e termina il documento
        xml.writeEndElement();
        xml.writeEndDocument();
        xml.close();

        return risultato.toString();
    }
}