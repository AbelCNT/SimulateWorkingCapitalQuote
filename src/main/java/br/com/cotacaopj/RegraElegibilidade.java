package br.com.cotacaopj;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

final class RegraElegibilidade {
    enum Motivo {
        INADIMPLENCIA, TEMPO_DE_ATIVIDADE_INSUFICIENTE, LIMITE_EXCEDIDO
    }

    private final Predicate<Cotacao> rejeita;
    private final Motivo motivo;
    private final RegraElegibilidade proxima;

    private RegraElegibilidade(Predicate<Cotacao> rejeita, Motivo motivo,
                               RegraElegibilidade proxima) {
        this.rejeita = rejeita;
        this.motivo = motivo;
        this.proxima = proxima;
    }

    static RegraElegibilidade cadeiaPadrao() {
        var limite = new RegraElegibilidade(
                pedido -> pedido.valor().compareTo(new BigDecimal("100000")) > 0,
                Motivo.LIMITE_EXCEDIDO, null);
        var tempo = new RegraElegibilidade(pedido -> pedido.mesesDeAtividade() < 6,
                Motivo.TEMPO_DE_ATIVIDADE_INSUFICIENTE, limite);
        return new RegraElegibilidade(Cotacao::inadimplente, Motivo.INADIMPLENCIA, tempo);
    }

    Optional<Motivo> avaliar(Cotacao pedido, List<Motivo> regrasVerificadas) {
        regrasVerificadas.add(motivo);
        if (rejeita.test(pedido)) {
            return Optional.of(motivo);
        }
        if (proxima == null) {
            return Optional.empty();
        }
        return proxima.avaliar(pedido, regrasVerificadas);
    }
}
