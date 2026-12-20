package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Rg;

public record BuscarColaboradorRequest(

        String tenantId,
        String colaboradorId,
        String nome,
        String cpf,
        String rg,
        Integer pagina,
        Integer tamanho

) {

    public RequisicaoFiltroColaborador toDomain() {
        return new RequisicaoFiltroColaborador(
                tenantId,
                colaboradorId,
                nome,
                cpf == null || cpf.isBlank() ? null : new Cpf(cpfParaBusca(cpf)),
                rg == null || rg.isBlank() ? null : new Rg(rg),
                pagina == null ? 0 : pagina,
                tamanho == null ? 10 : tamanho
        );
    }

    private static String cpfParaBusca(String cpf) {
        String digitos = Cpf.normalizar(cpf);
        return digitos.isEmpty() ? cpf.trim() : digitos;
    }
}
