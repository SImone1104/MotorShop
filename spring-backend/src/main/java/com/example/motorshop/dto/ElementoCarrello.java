package com.example.motorshop.dto;

public record ElementoCarrello(
        Integer idProdotto,
        String nome,
        String prezzoUnitario,
        Integer quantita,
        String immagine
) {
}