package com.example.motorshop.repository;

import com.example.motorshop.model.Ordine;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface OrdineRepository
        extends CrudRepository<Ordine, Long> {

    Optional<Ordine> findByIdAndUtenteId(Long id, Long utenteId);

    List<Ordine> findAllByUtenteIdOrderByDataOrdineDesc(
            Long utenteId
    );
}