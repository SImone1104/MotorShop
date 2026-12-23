package com.example.jakartabackend.db;

import com.example.jakartabackend.mvc.Prodotto;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.Decimal128;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import java.util.Arrays;

import java.util.ArrayList;
import java.util.List;

public class ProdottoRepository {

    private MongoCollection<Document> collezione() {
        return MongoDBConnection.getDatabase().getCollection("prodotti");
    }

    public Prodotto trovaPerId(int id) {
        Document documento = collezione().find(new Document("id", id)).first();
        return documento == null ? null : leggiProdotto(documento);
    }

    public List<Prodotto> trovaPerCategoria(String categoria) {

        return collezione().aggregate(Arrays.asList(

                        // Seleziona i prodotti della categoria
                        Aggregates.match(Filters.eq("categoria", categoria)),

                        // Estrae casualmente fino a 5 prodotti
                        Aggregates.sample(5)

                )).map(this::leggiProdotto)
                .into(new ArrayList<Prodotto>());
    }

    public List<Prodotto> trovaTutti() {
        return collezione().find()
                .sort(new Document("id", 1))
                .map(this::leggiProdotto)
                .into(new ArrayList<Prodotto>());
    }

    public boolean inserisci(Prodotto prodotto) {
        try {
            collezione().insertOne(campiModificabili(prodotto).append("id", prodotto.getId()));
            return true;
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                return false;
            }
            throw e;
        }
    }

    public boolean aggiorna(Prodotto prodotto) {
        return collezione().updateOne(
                new Document("id", prodotto.getId()),
                new Document("$set", campiModificabili(prodotto))
        ).getMatchedCount() == 1;
    }

    // Imposta il prodotto come esaurito
    public void elimina(int id) {

        collezione().updateOne(
                new Document("id", id),
                new Document("$set",
                        new Document("disponibilita", "Esaurito"))
        );
    }

    private Prodotto leggiProdotto(Document documento) {
        Prodotto prodotto = new Prodotto();
        prodotto.setId(documento.getInteger("id"));
        prodotto.setNome(documento.getString("nome"));
        prodotto.setCategoria(documento.getString("categoria"));
        prodotto.setDescrizione(documento.getString("descrizione"));
        prodotto.setPrezzo(documento.get("prezzo", Decimal128.class).bigDecimalValue());
        prodotto.setMarca(documento.getString("marca"));
        prodotto.setImmagine(documento.getString("immagine"));
        prodotto.setDisponibilita(documento.getString("disponibilita"));
        return prodotto;
    }

    private Document campiModificabili(Prodotto prodotto) {
        return new Document("nome", prodotto.getNome())
                .append("categoria", prodotto.getCategoria())
                .append("descrizione", prodotto.getDescrizione())
                .append("prezzo", new Decimal128(prodotto.getPrezzo()))
                .append("marca", prodotto.getMarca())
                .append("immagine", prodotto.getImmagine())
                .append("disponibilita", prodotto.getDisponibilita());
    }
}