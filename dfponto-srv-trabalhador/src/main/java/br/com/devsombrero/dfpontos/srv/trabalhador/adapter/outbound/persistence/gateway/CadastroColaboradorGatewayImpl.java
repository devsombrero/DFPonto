package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.gateway;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.CadastroColaboradorEntity;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.mapper.CadastroColaboradorMapper;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.repository.CadastroColaboradorRepository;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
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
    @Transactional(readOnly = true)
    public Optional<CadastroColaborador> buscarPorId(
            final String id
    ) {
        System.out.println("BUSCANDO = " + id);
        return repository
                .findById(id)
                .map(CadastroColaboradorMapper::toDomain);
    }

    @Override
    @Transactional
    public void removerPorId(String id) {
        repository.deleteById(id);
    }
}