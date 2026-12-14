package br.com.cotacaopj;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
final class CotacaoFacade {
    private final RegraElegibilidade cadeia = RegraElegibilidade.cadeiaPadrao();
    private final Map<Cotacao.Produto, PoliticaPreco> precos = Map.of(
            Cotacao.Produto.CAPITAL_GIRO, new PrecoCapitalGiro(),
            Cotacao.Produto.ANTECIPACAO_RECEBIVEIS, new PrecoAntecipacao());

    Resultado simular(Cotacao pedido) {
        var verificadas = new ArrayList<RegraElegibilidade.Motivo>();
        var motivo = cadeia.avaliar(pedido, verificadas);
        if (motivo.isPresent()) {
            log.info("Cotação recusada: produto={}, motivo={}, regrasVerificadas={}",
                    pedido.produto(), motivo.get(), verificadas);

            return new Recusada(motivo.get(), List.copyOf(verificadas));
        }

        BigDecimal taxa = precos.get(pedido.produto()).taxaPercentual(pedido);
        BigDecimal custo = pedido.valor().multiply(taxa).movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
        return new Aprovada(pedido.produto(), pedido.valor(), taxa, custo,
                pedido.valor().add(custo), List.copyOf(verificadas));
    }

    sealed interface Resultado permits Aprovada, Recusada {
        String status();
    }

    record Aprovada(Cotacao.Produto produto, BigDecimal valor, BigDecimal taxaPercentual,
                    BigDecimal custo, BigDecimal total,
                    List<RegraElegibilidade.Motivo> regrasVerificadas) implements Resultado {
        @Override
        @JsonProperty("status")
        public String status() {
            return "APROVADA";
        }
    }

    record Recusada(RegraElegibilidade.Motivo motivo,
                    List<RegraElegibilidade.Motivo> regrasVerificadas) implements Resultado {
        @Override
        @JsonProperty("status")
        public String status() {
            return "RECUSADA";
        }
    }
}
