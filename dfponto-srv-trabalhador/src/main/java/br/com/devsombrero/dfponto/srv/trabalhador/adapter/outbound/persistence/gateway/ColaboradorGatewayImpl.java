package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.gateway;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.mapper.ColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.ColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Documentos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Endereco;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Rg;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ColaboradorGatewayImpl implements ColaboradorGateway {

    public static final String CAMPO_CPF = "oCpf.cpf";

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
    public Paginado<Colaborador> buscarPorFiltros(
            final RequisicaoFiltroColaborador filtro
    ) {
        Query query = new Query();

        if (preenchido(filtro.tenantId())) {
            query.addCriteria(Criteria.where("cTenant").is(filtro.tenantId()));
        }

        if (preenchido(filtro.colaboradorId())) {
            query.addCriteria(Criteria.where("_id").is(filtro.colaboradorId()));
        }

        if (preenchido(filtro.nome())) {
            query.addCriteria(
                    Criteria.where("dNome").regex(".*" + Pattern.quote(filtro.nome().trim()) + ".*", "i")
            );
        }

        if (filtro.cpf() != null && preenchido(filtro.cpf().getCpf())) {
            query.addCriteria(Criteria.where(CAMPO_CPF).is(filtro.cpf().getCpf()));
        }

        if (filtro.rg() != null && preenchido(filtro.rg().getNumero())) {
            query.addCriteria(Criteria.where("oRg.numero").is(filtro.rg().getNumero()));
        }

        int pagina = filtro.pagina();
        int tamanho = filtro.tamanho();

        long total = mongoTemplate.count(query, ColaboradorEntity.class);

        query.with(PageRequest.of(pagina, tamanho));

        List<Colaborador> conteudo = mongoTemplate
                .find(query, ColaboradorEntity.class)
                .stream()
                .map(ColaboradorMapper::toDomain)
                .toList();

        return new Paginado<>(
                conteudo,
                pagina,
                (int) Math.ceil((double) total / tamanho),
                (int) total,
                tamanho
        );
    }

    @Override
    public Colaborador salvar(final Colaborador colaborador) {
        ColaboradorEntity salvo = repository.save(ColaboradorMapper.toEntity(colaborador));
        return ColaboradorMapper.toDomain(salvo);
    }

    @Override
    public Colaborador atualizar(final Colaborador colaborador) {
        Update update = new Update();
        definir(update, "dNome", colaborador.getNome());
        definir(update, "dNomeSocial", colaborador.getNomeSocial());
        if (colaborador.getCpf() != null) {
            definir(update, CAMPO_CPF, colaborador.getCpf().getCpf());
        }
        definirRg(update, colaborador.getRg());
        if (colaborador.getPisPasep() != null) {
            definir(update, "oPisPasep.pisPasep", colaborador.getPisPasep().getPisPasep());
        }
        definir(update, "dtNascimento", colaborador.getDataNascimento());
        definir(update, "dSexo", colaborador.getSexo());
        definir(update, "dEstadoCivil", colaborador.getEstadoCivil());
        definir(update, "dNacionalidade", colaborador.getNacionalidade());
        definirFiliacao(update, colaborador.getFiliacao());
        definirContatos(update, colaborador.getContatos());
        definirEndereco(update, colaborador.getEndereco());
        definirDocumentos(update, colaborador.getDocumentos());
        definir(update, "dFotoPerfil", colaborador.getFotoPerfil());
        definir(update, "dStatus", colaborador.getStatus());
        update.set("dhAtualizacao", LocalDateTime.now());

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(colaborador.getId())),
                update,
                ColaboradorEntity.class
        );

        return buscarPorId(colaborador.getId())
                .orElseThrow(() -> new EntidadeNotFoundException(
                        "Colaborador não encontrado: " + colaborador.getId()
                ));
    }

    @Override
    public Optional<Colaborador> buscarPorId(final String id) {
        return repository.findById(id).map(ColaboradorMapper::toDomain);
    }

    @Override
    public void removerPorId(final String id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existePorCpf(final String cpf) {
        return mongoTemplate.exists(
                Query.query(Criteria.where(CAMPO_CPF).is(cpf)),
                ColaboradorEntity.class
        );
    }

    @Override
    public boolean existePorCpfEIdDiferente(final String cpf, final String id) {
        return mongoTemplate.exists(
                Query.query(Criteria.where(CAMPO_CPF).is(cpf).and("_id").ne(id)),
                ColaboradorEntity.class
        );
    }

    private static void definirRg(final Update update, final Rg rg) {
        if (rg != null) {
            definir(update, "oRg.numero", rg.getNumero());
            definir(update, "oRg.orgaoEmissor", rg.getOrgaoEmissor());
            definir(update, "oRg.uf", rg.getUf());
        }
    }

    private static void definirFiliacao(final Update update, final Filiacao filiacao) {
        if (filiacao != null) {
            definir(update, "oFiliacao.mae", filiacao.getMae());
            definir(update, "oFiliacao.pai", filiacao.getPai());
        }
    }

    private static void definirContatos(final Update update, final Contatos contatos) {
        if (contatos != null) {
            definir(update, "oContatos.emailCorporativo", contatos.getEmailCorporativo());
            definir(update, "oContatos.emailPessoal", contatos.getEmailPessoal());
            definir(update, "oContatos.celular", contatos.getCelular());
            definir(update, "oContatos.telefone", contatos.getTelefone());
        }
    }

    private static void definirEndereco(final Update update, final Endereco endereco) {
        if (endereco != null) {
            definir(update, "oEndereco.cep", endereco.getCep());
            definir(update, "oEndereco.logradouro", endereco.getLogradouro());
            definir(update, "oEndereco.numero", endereco.getNumero());
            definir(update, "oEndereco.complemento", endereco.getComplemento());
            definir(update, "oEndereco.bairro", endereco.getBairro());
            definir(update, "oEndereco.cidade", endereco.getCidade());
            definir(update, "oEndereco.uf", endereco.getUf());
        }
    }

    private static void definirDocumentos(final Update update, final Documentos documentos) {
        if (documentos != null) {
            definir(update, "oDocumentos.ctpsNumero", documentos.getCtpsNumero());
            definir(update, "oDocumentos.ctpsSerie", documentos.getCtpsSerie());
            definir(update, "oDocumentos.cnhNumero", documentos.getCnhNumero());
            definir(update, "oDocumentos.reservista", documentos.getReservista());
            definir(update, "oDocumentos.tituloEleitor", documentos.getTituloEleitor());
        }
    }

    private static void definir(final Update update, final String campo, final Object valor) {
        if (valor == null || valor instanceof String texto && texto.isBlank()) {
            return;
        }
        update.set(campo, valor);
    }

    private static boolean preenchido(final String valor) {
        return valor != null && !valor.isBlank();
    }
}
