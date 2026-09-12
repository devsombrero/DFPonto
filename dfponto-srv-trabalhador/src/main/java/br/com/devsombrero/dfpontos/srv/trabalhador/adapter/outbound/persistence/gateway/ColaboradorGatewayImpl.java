package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.gateway;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.mapper.ColaboradorMapper;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.repository.ColaboradorRepository;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ColaboradorGatewayImpl implements ColaboradorGateway {

    private final ColaboradorRepository repository;

    public ColaboradorGatewayImpl(
            final ColaboradorRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Colaborador salvar(
            final Colaborador colaborador
    ) {

        ColaboradorEntity entity =
                ColaboradorMapper.toEntity(colaborador);

        ColaboradorEntity salvo =
                repository.save(entity);

        return ColaboradorMapper.toDomain(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Colaborador> buscarPorId(
            final String id
    ) {
        return repository
                .findById(id)
                .map(ColaboradorMapper::toDomain);
    }

    @Override
    @Transactional
    public void removerPorId(
            final String id
    ) {
        repository.deleteById(id);
    }
}