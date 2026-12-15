package br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa;

import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;

public interface BuscarEmpresaInputPort {
    RetornoEmpresa buscarPorId(String id);
    RetornoEmpresa buscarPorCnpj(String cnpj);
}
