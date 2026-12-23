package com.example.motorshop.xml;

import com.example.motorshop.dto.ElementoCarrello;

import javax.xml.stream.*;
import java.io.StringWriter;
import java.util.List;

public class CarrelloXmlConverter {

    public static String converti(List<ElementoCarrello> elementi)
            throws XMLStreamException {

        StringWriter risultato = new StringWriter();

        XMLStreamWriter xml = XMLOutputFactory.newFactory()
                .createXMLStreamWriter(risultato);

        xml.writeStartDocument("UTF-8", "1.0");

        // Apre la radice
        xml.writeStartElement("carrello");

        for (ElementoCarrello e : elementi) {

            xml.writeStartElement("elemento");

            // ID prodotto
            xml.writeStartElement("idProdotto");
            xml.writeCharacters(e.idProdotto().toString());
            xml.writeEndElement();

            // Nome
            xml.writeStartElement("nome");
            xml.writeCharacters(e.nome());
            xml.writeEndElement();

            // Prezzo unitario
            xml.writeStartElement("prezzoUnitario");
            xml.writeCharacters(e.prezzoUnitario());
            xml.writeEndElement();

            // Quantità
            xml.writeStartElement("quantita");
            xml.writeCharacters(e.quantita().toString());
            xml.writeEndElement();

            // Immagine
            xml.writeStartElement("immagine");
            xml.writeCharacters(e.immagine());
            xml.writeEndElement();

            // Chiude elemento
            xml.writeEndElement();
        }

        // Chiude carrello
        xml.writeEndElement();

        xml.writeEndDocument();
        xml.close();

        return risultato.toString();
    }
}