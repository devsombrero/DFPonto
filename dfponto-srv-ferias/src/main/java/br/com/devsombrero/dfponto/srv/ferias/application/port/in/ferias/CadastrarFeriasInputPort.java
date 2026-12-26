package br.com.devsombrero.dfponto.srv.ferias.application.port.in.ferias;

import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;

public interface CadastrarFeriasInputPort {

    RetornoFerias cadastrar(Ferias ferias);
}
