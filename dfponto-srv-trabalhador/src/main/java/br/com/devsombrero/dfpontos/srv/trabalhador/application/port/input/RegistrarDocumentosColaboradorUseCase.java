package br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;

public interface RegistrarDocumentosColaboradorUseCase {
    RetornoEtapaCadastro preencherDocumentos(RequisicaoDocumentos documentos);
}
