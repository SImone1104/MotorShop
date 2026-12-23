package com.example.motorshop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RiepilogoOrdine(
        Long id,
        LocalDateTime dataOrdine,
        BigDecimal totale
) {}