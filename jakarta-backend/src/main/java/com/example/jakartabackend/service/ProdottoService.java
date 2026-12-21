package com.example.jakartabackend.service;

import com.example.jakartabackend.db.ProdottoRepository;
import com.example.jakartabackend.mvc.Prodotto;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ProdottoService {

    private static final List<String> CATEGORIE = Arrays.asList(
            "caschi", "gomme", "abbigliamento", "accessori", "manutenzione"
    );

    private final ProdottoRepository repository = new ProdottoRepository();

    public Prodotto trovaPerId(int id) {
        return repository.trovaPerId(id);
    }

    public List<Prodotto> trovaPerCategoria(String categoria) {
        controllaCategoria(categoria);
        return repository.trovaPerCategoria(categoria);
    }

    public List<Prodotto> trovaTutti() {
        return repository.trovaTutti();
    }

    public boolean inserisci(Prodotto prodotto) {
        controllaDati(prodotto);
        return repository.inserisci(prodotto);
    }

    public boolean aggiorna(Prodotto prodotto) {
        controllaDati(prodotto);
        return repository.aggiorna(prodotto);
    }

    public void elimina(int id) {
        repository.elimina(id);
    }

    private void controllaCategoria(String categoria) {
        if (!CATEGORIE.contains(categoria)) {
            throw new IllegalArgumentException("Categoria non valida");
        }
    }

    private void controllaDati(Prodotto prodotto) {
        controllaCategoria(prodotto.getCategoria());

        if (prodotto.getId() <= 0) {
            throw new IllegalArgumentException("L'ID deve essere positivo");
        }

        BigDecimal prezzo = prodotto.getPrezzo();
        if (prezzo == null || prezzo.signum() < 0 || prezzo.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Prezzo non valido");
        }

        String disponibilita = prodotto.getDisponibilita();
        if (!"Disponibile".equals(disponibilita) && !"Esaurito".equals(disponibilita)) {
            throw new IllegalArgumentException("Disponibilità non valida");
        }
    }
}