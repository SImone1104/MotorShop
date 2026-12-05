package com.example.jakartabackend.xml;

import org.bson.Document;
import org.bson.types.Decimal128;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import java.io.StringWriter;
import java.util.List;

public class ProdottiXmlConverter {

    public String converti(String categoria, List<Document> prodotti)
            throws XMLStreamException {

        StringWriter risultato = new StringWriter();

        XMLStreamWriter xml = XMLOutputFactory.newFactory()
                .createXMLStreamWriter(risultato);

        xml.writeStartDocument("UTF-8", "1.0");

        // Apre l'elemento radice e aggiunge la categoria
        xml.writeStartElement("prodotti");
        xml.writeAttribute("categoria", categoria);

        for (Document prodotto : prodotti) {

            // Apre il singolo prodotto
            xml.writeStartElement("prodotto");


            // Identificativo
            xml.writeStartElement("id");
            xml.writeCharacters(prodotto.get("id").toString());
            xml.writeEndElement();


            // Nome
            xml.writeStartElement("nome");
            xml.writeCharacters(prodotto.getString("nome"));
            xml.writeEndElement();


            // Descrizione
            xml.writeStartElement("descrizione");
            xml.writeCharacters(prodotto.getString("descrizione"));
            xml.writeEndElement();


            // Prezzo: converte Decimal128 in testo decimale
            Decimal128 prezzo = prodotto.get("prezzo", Decimal128.class);

            xml.writeStartElement("prezzo");
            xml.writeCharacters(prezzo.bigDecimalValue().toPlainString());
            xml.writeEndElement();


            // Marca
            xml.writeStartElement("marca");
            xml.writeCharacters(prodotto.getString("marca"));
            xml.writeEndElement();


            // Percorso dell'immagine
            xml.writeStartElement("immagine");
            xml.writeCharacters(prodotto.getString("immagine"));
            xml.writeEndElement();


            // Disponibilità
            xml.writeStartElement("disponibilita");
            xml.writeCharacters(prodotto.getString("disponibilita"));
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