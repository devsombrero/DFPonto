package br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.rest.bancohoras;

import br.com.devsombrero.dfponto.srv.bancohoras.adapter.in.dto.RequisicaoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoExtrato;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoSaldo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

@Tag(name = "BancoHorasController", description = "Endpoints do banco de horas")
public interface SwaggerBancoHorasController {

    @Operation(summary = "Registrar lançamento manual", description = "Registra um AJUSTE (minutos com sinal), uma COMPENSACAO ou um PAGAMENTO (minutos positivos, debitados do saldo).")
    @ApiResponse(responseCode = "201", description = "Lançamento registrado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Tipo não manual, data futura, vínculo inativo ou saldo insuficiente")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping("/lancamentos")
    ResponseEntity<RetornoLancamento> registrar(@RequestBody(description = "Dados do lançamento") RequisicaoLancamento requisicao);

    @Operation(summary = "Remover lançamento manual", description = "Remove um lançamento manual. Lançamentos automáticos só mudam pela apuração.")
    @ApiResponse(responseCode = "204", description = "Lançamento removido")
    @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Lançamento automático")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/lancamentos/{id}")
    ResponseEntity<Void> remover(@Parameter(description = "ID do lançamento", required = true) String id);

    @Operation(summary = "Buscar lançamento por ID", description = "Busca um lançamento automático ou manual.")
    @ApiResponse(responseCode = "200", description = "Lançamento encontrado")
    @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/lancamentos/{id}")
    RetornoLancamento buscarPorId(@Parameter(description = "ID do lançamento", required = true) String id);

    @Operation(summary = "Extrato do banco de horas", description = "Retorna o saldo anterior ao período, os lançamentos do período em ordem de data com o saldo acumulado e o saldo final.")
    @ApiResponse(responseCode = "200", description = "Extrato retornado")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/extrato")
    RetornoExtrato extrato(
            @Parameter(description = "ID do vínculo", required = true) String vinculoId,
            @Parameter(description = "Data inicial inclusiva (yyyy-MM-dd)", required = true) LocalDate dataInicio,
            @Parameter(description = "Data final inclusiva (yyyy-MM-dd)", required = true) LocalDate dataFim
    );

    @Operation(summary = "Saldo atual", description = "Soma de todos os lançamentos do vínculo, em minutos.")
    @ApiResponse(responseCode = "200", description = "Saldo retornado")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/saldo")
    RetornoSaldo saldo(@Parameter(description = "ID do vínculo", required = true) String vinculoId);
}
