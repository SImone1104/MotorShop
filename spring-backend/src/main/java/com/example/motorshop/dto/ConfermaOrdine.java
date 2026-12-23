package com.example.motorshop.dto;

import java.math.BigDecimal;

public record ConfermaOrdine(
        Long id,
        BigDecimal totale
) {}