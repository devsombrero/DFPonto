package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.gateway;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity.CadastroColaboradorEntity;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.mapper.CadastroColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.CadastroColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CadastroColaboradorGatewayImpl
        implements CadastroColaboradorGateway {

    private final CadastroColaboradorRepository repository;

    public CadastroColaboradorGatewayImpl(
            final CadastroColaboradorRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public CadastroColaborador salvar(
            final CadastroColaborador cadastro
    ) {

        CadastroColaboradorEntity entity =
                CadastroColaboradorMapper.toEntity(cadastro);

        CadastroColaboradorEntity salvo =
                repository.save(entity);

        return CadastroColaboradorMapper.toDomain(salvo);
    }

    @Override
    public Optional<CadastroColaborador> buscarPorId(
            final String id
    ) {
        return repository
                .findById(id)
                .map(CadastroColaboradorMapper::toDomain);
    }

    @Override
    public void removerPorId(String id) {
        repository.deleteById(id);
    }
}