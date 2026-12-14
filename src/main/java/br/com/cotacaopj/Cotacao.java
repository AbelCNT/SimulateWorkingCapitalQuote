package br.com.cotacaopj;

import java.math.BigDecimal;

record Cotacao(Produto produto, BigDecimal valor, int mesesDeAtividade, boolean inadimplente) {
    enum Produto {
        CAPITAL_GIRO, ANTECIPACAO_RECEBIVEIS
    }
}
