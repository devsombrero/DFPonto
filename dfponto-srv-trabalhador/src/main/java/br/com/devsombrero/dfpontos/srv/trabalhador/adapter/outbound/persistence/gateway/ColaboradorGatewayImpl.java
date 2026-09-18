package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.gateway;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.mapper.ColaboradorMapper;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.outbound.persistence.repository.ColaboradorRepository;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ColaboradorGatewayImpl implements ColaboradorGateway {

    private final MongoTemplate mongoTemplate;

    private final ColaboradorRepository repository;

    public ColaboradorGatewayImpl(
            final MongoTemplate mongoTemplate,
            final ColaboradorRepository repository
    ) {
        this.mongoTemplate = mongoTemplate;
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Paginado<Colaborador> buscarPorFiltros(
            final RequisicaoFiltroColaborador filtro
    ) {

        Query query = new Query();

        if (filtro.tenantId() != null && !filtro.tenantId().isBlank()) {
            query.addCriteria(
                    Criteria.where("cTenant")
                            .is(filtro.tenantId())
            );
        }

        if (filtro.colaboradorId() != null && !filtro.colaboradorId().isBlank()) {
            query.addCriteria(
                    Criteria.where("_id")
                            .is(filtro.colaboradorId())
            );
        }

        if (filtro.nome() != null && !filtro.nome().isBlank()) {
            query.addCriteria(
                    Criteria.where("dNome")
                            .regex(".*" + filtro.nome().trim() + ".*", "i")
            );
        }

        if (filtro.cpf() != null
                && filtro.cpf().getCpf() != null
                && !filtro.cpf().getCpf().isBlank()) {

            query.addCriteria(
                    Criteria.where("oCpf.cpf")
                            .is(filtro.cpf().getCpf())
            );
        }

        if (filtro.rg() != null
                && filtro.rg().getNumero() != null
                && !filtro.rg().getNumero().isBlank()) {

            query.addCriteria(
                    Criteria.where("oRg.numero")
                            .is(filtro.rg().getNumero())
            );
        }

        int pagina = filtro.pagina() == null ? 0 : filtro.pagina();
        int tamanho = filtro.tamanho() == null ? 10 : filtro.tamanho();

        long total = mongoTemplate.count(
                query,
                ColaboradorEntity.class
        );

        query.with(PageRequest.of(pagina, tamanho));

        List<Colaborador> conteudo = mongoTemplate
                .find(query, ColaboradorEntity.class)
                .stream()
                .map(ColaboradorMapper::toDomain)
                .toList();

        return new Paginado<>(
                conteudo,
                pagina,
                total == 0
                        ? 0
                        : (int) Math.ceil((double) total / tamanho),
                (int) total,
                tamanho
        );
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
    @Transactional
    public Colaborador atualizar(
            final Colaborador colaborador
    ) {

        Query query = Query.query(
                Criteria.where("_id").is(colaborador.getId())
        );

        Update update = new Update();

        adicionarSeNaoNulo(update, "cTenant", colaborador.getTenantId());
        adicionarSeNaoNulo(update, "cMatricula", colaborador.getMatricula());
        adicionarSeNaoNulo(update, "dNome", colaborador.getNome());
        adicionarSeNaoNulo(update, "dNomeSocial", colaborador.getNomeSocial());
        adicionarSeNaoNulo(update, "oCpf", colaborador.getCpf());
        adicionarSeNaoNulo(update, "oRg", colaborador.getRg());
        adicionarSeNaoNulo(update, "oPisPasep", colaborador.getPisPasep());
        adicionarSeNaoNulo(update, "dtNascimento", colaborador.getDataNascimento());
        adicionarSeNaoNulo(update, "dSexo", colaborador.getSexo());
        adicionarSeNaoNulo(update, "dEstadoCivil", colaborador.getEstadoCivil());
        adicionarSeNaoNulo(update, "dNacionalidade", colaborador.getNacionalidade());
        adicionarSeNaoNulo(update, "oFiliacao", colaborador.getFiliacao());
        adicionarSeNaoNulo(update, "oContatos", colaborador.getContatos());
        adicionarSeNaoNulo(update, "oEndereco", colaborador.getEndereco());
        adicionarSeNaoNulo(update, "oDocumentos", colaborador.getDocumentos());
        adicionarSeNaoNulo(update, "dFotoPerfil", colaborador.getFotoPerfil());

        update.set("dhAtualizacao", LocalDateTime.now());

        mongoTemplate.updateFirst(
                query,
                update,
                ColaboradorEntity.class
        );

        return buscarPorId(colaborador.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Colaborador não encontrado."
                        )
                );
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

    private void adicionarSeNaoNulo(
            final Update update,
            final String campo,
            final Object valor
    ) {
        if (valor != null) {
            update.set(campo, valor);
        }
    }

}