package br.com.cotacaopj;

import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cotacoes")
public class CotacaoController {
    private final CotacaoFacade facade;

    CotacaoController(CotacaoFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    public ResponseEntity<CotacaoFacade.Resultado> simular(@Valid @RequestBody CotacaoRequest pedido) {
        return responder(pedido);
    }

    @GetMapping
    public ResponseEntity<CotacaoFacade.Resultado> simularPorUrl(@Valid @ModelAttribute CotacaoRequest pedido) {
        return responder(pedido);
    }

    private ResponseEntity<CotacaoFacade.Resultado> responder(CotacaoRequest pedido) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(facade.simular(pedido.paraDominio()));
    }
}
