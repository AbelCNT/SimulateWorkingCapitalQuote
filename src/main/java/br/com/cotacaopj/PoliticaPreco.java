package br.com.cotacaopj;

import java.math.BigDecimal;

interface PoliticaPreco {
    BigDecimal taxaPercentual(Cotacao pedido);
}

final class PrecoCapitalGiro implements PoliticaPreco {
    @Override
    public BigDecimal taxaPercentual(Cotacao pedido) {
        if (pedido.mesesDeAtividade() >= 24) {
            return new BigDecimal("2.10");
        }
        return new BigDecimal("2.50");
    }
}

final class PrecoAntecipacao implements PoliticaPreco {
    @Override
    public BigDecimal taxaPercentual(Cotacao pedido) {
        if (pedido.valor().compareTo(new BigDecimal("20000")) >= 0) {
            return new BigDecimal("1.45");
        }
        return new BigDecimal("1.75");
    }
}
