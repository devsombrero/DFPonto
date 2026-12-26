package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.rest.bancohoras;

import br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.dto.RequisicaoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.service.BancoHorasService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/banco-horas")
@RequiredArgsConstructor
public class BancoHorasController implements SwaggerBancoHorasController {

    private final BancoHorasService bancoHorasService;

    @Override
    public ResponseEntity<RetornoLancamento> registrar(@Validated @RequestBody RequisicaoLancamento requisicao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bancoHorasService.registrar(
                requisicao.vinculoId(),
                requisicao.data(),
                requisicao.tipo(),
                requisicao.minutos(),
                requisicao.justificativa()
        ));
    }

    @Override
    public ResponseEntity<Void> remover(@PathVariable String id) {
        bancoHorasService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public RetornoLancamento buscarPorId(@PathVariable String id) {
        return bancoHorasService.buscarPorId(id);
    }

    @Override
    public RetornoExtrato extrato(
            @RequestParam String vinculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        return bancoHorasService.extrato(vinculoId, dataInicio, dataFim);
    }

    @Override
    public RetornoSaldo saldo(@RequestParam String vinculoId) {
        return bancoHorasService.saldo(vinculoId);
    }
}
