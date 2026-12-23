package com.example.motorshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "carrello",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"utente_id", "prodotto_id"}
        ))
public class Carrello {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // corrisponde ad un autoincrement
    private Long id;

    @Column(name = "utente_id", nullable = false)
    private Long utenteId;

    @Column(name = "prodotto_id", nullable = false)
    private Integer prodottoId;

    @Column(nullable = false)
    private Integer quantita;

    public Carrello() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUtenteId() {
        return utenteId;
    }

    public void setUtenteId(Long utenteId) {
        this.utenteId = utenteId;
    }

    public Integer getProdottoId() {
        return prodottoId;
    }

    public void setProdottoId(Integer prodottoId) {
        this.prodottoId = prodottoId;
    }

    public Integer getQuantita() {
        return quantita;
    }

    public void setQuantita(Integer quantita) {
        this.quantita = quantita;
    }
}