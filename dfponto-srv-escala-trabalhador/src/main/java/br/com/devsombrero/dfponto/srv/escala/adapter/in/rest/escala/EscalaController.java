package br.com.devsombrero.dfponto.srv.escala.adapter.in.rest.escala;

import br.com.devsombrero.dfponto.srv.escala.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.escala.adapter.in.dto.RequisicaoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.escala.domain.service.EscalaService;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/escalas")
@RequiredArgsConstructor
public class EscalaController implements SwaggerEscalaController {

    private final EscalaService escalaService;

    @Override
    public Paginado<RetornoEscala> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return escalaService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEscala cadastrar(
            @Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoEscala requisicaoEscala
    ) {
        return escalaService.cadastrar(requisicaoEscala.toDomain());
    }

    @Override
    public RetornoEscala buscarPorId(@PathVariable String id) {
        return escalaService.buscarPorId(id);
    }

    @Override
    public List<RetornoEscala> buscarPorVinculoId(@RequestParam String vinculoId) {
        return escalaService.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoEscala buscarVigente(
            @RequestParam String vinculoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return escalaService.buscarVigente(vinculoId, data);
    }

    @Override
    public RetornoEscala atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoEscala requisicaoEscala
    ) {
        return escalaService.atualizar(id, requisicaoEscala.toDomain());
    }

    @Override
    public void apagar(@PathVariable String id) {
        escalaService.apagar(id);
    }
}
