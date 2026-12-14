package br.com.cotacaopj;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CotacaoRequest(
        @NotNull Cotacao.Produto produto,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal valor,
        @NotNull @PositiveOrZero Integer mesesDeAtividade,
        @NotNull Boolean inadimplente) {

    Cotacao paraDominio() {
        return new Cotacao(produto, valor.setScale(2), mesesDeAtividade, inadimplente);
    }
}
