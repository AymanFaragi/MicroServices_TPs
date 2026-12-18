package com.example.integration;

import java.math.BigDecimal;

public record CommandeDto(String client, BigDecimal montant) {
}
