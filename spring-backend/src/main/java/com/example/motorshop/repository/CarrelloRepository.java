package com.example.motorshop.repository;

import com.example.motorshop.model.Carrello;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CarrelloRepository
        extends CrudRepository<Carrello, Long> {

    Optional<Carrello> findByUtenteIdAndProdottoId(
            Long utenteId, Integer prodottoId);

    List<Carrello> findAllByUtenteId(Long utenteId);
}