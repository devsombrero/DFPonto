package br.com.devsombrero.dfponto.srv.jornada.adapter.in.rest.jornada;

import br.com.devsombrero.dfponto.srv.jornada.adapter.in.dto.RequisicaoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.jornada.domain.service.JornadaService;
import br.com.devsombrero.dfponto.srv.jornada.adapter.in.dto.Cadastro;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/jornadas")
@RequiredArgsConstructor
public class JornadaController implements SwaggerJornadaController {

    private final JornadaService jornadaService;

    @Override
    public Paginado<RetornoJornada> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return jornadaService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoJornada cadastrar(@Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoJornada requisicaoJornada) {
        return jornadaService.cadastrar(requisicaoJornada.toDomain());
    }

    @Override
    public RetornoJornada buscarPorId(@PathVariable String id) {
        return jornadaService.buscarPorId(id);
    }

    @Override
    public RetornoJornada buscarPorDescricao(@RequestParam String descricao) {
        return jornadaService.buscarPorDescricao(descricao);
    }

    @Override
    public RetornoJornada atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoJornada requisicaoJornada
    ) {
        return jornadaService.atualizar(id, requisicaoJornada.toDomain());
    }

    @Override
    public void apagar(@PathVariable String id) {
        jornadaService.apagar(id);
    }
}
