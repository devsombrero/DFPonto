package br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa;

import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;

public interface CadastrarEmpresaInputPort {
    RetornoEmpresa cadastrar(Empresa empresa);
}
