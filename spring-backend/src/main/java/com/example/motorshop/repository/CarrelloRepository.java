package com.example.motorshop.repository;

import com.example.motorshop.model.Carrello;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarrelloRepository
        extends JpaRepository<Carrello, Long> {

    Optional<Carrello> findByUtenteIdAndProdottoId(
            Long utenteId, Integer prodottoId);

    List<Carrello> findAllByUtenteId(Long utenteId);
}