package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.gateway.CadastroColaboradorGatewayImpl;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.gateway.ColaboradorGatewayImpl;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.CadastroColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.repository.ColaboradorRepository;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.*;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TestcontainersConfiguration;
import br.com.devsombrero.dfponto.srv.trabalhador.support.TrabalhadorFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ColaboradorPersistenceTest {

    @Autowired
    private ColaboradorGatewayImpl gateway;
    @Autowired
    private CadastroColaboradorGatewayImpl cadastroGateway;
    @Autowired
    private ColaboradorRepository repository;
    @Autowired
    private CadastroColaboradorRepository cadastroRepository;

    private Colaborador salvo;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        cadastroRepository.deleteAll();
        Colaborador colaborador = TrabalhadorFixture.colaborador();
        colaborador.setId(null);
        salvo = gateway.salvar(colaborador);
    }

    private static RequisicaoFiltroColaborador filtro(String tenant, String id, String nome, Cpf cpf, Rg rg) {
        return new RequisicaoFiltroColaborador(tenant, id, nome, cpf, rg, 0, 1);
    }

    @Test
    void filtrosDevemCombinarCriterios() {
        Colaborador outro = TrabalhadorFixture.colaborador();
        outro.setId(null);
        outro.setNome("João (TI) Pereira");
        outro.setCpf(new Cpf(TrabalhadorFixture.OUTRO_CPF));
        outro.setRg(new Rg("999"));
        gateway.salvar(outro);

        Paginado<Colaborador> todos = gateway.buscarPorFiltros(filtro(null, " ", " ", new Cpf(" "), new Rg(" ")));
        assertThat(todos.getTotalConteudo()).isEqualTo(2);
        assertThat(todos.getTotalPaginas()).isEqualTo(2);
        assertThat(todos.getConteudo()).hasSize(1);

        assertThat(gateway.buscarPorFiltros(filtro("tenant-1", salvo.getId(), "maria", new Cpf(TrabalhadorFixture.CPF),
                new Rg("123456789"))).getConteudo()).extracting(Colaborador::getId).containsExactly(salvo.getId());
        assertThat(gateway.buscarPorFiltros(filtro(null, null, "(ti)", null, null)).getConteudo())
                .extracting(Colaborador::getNome).containsExactly("João (TI) Pereira");
        assertThat(gateway.buscarPorFiltros(filtro(null, null, null, new Cpf(), new Rg())).getTotalConteudo()).isEqualTo(2);
        assertThat(gateway.buscarPorFiltros(filtro(" ", null, null, null, new Rg("999"))).getTotalConteudo()).isEqualTo(1);
    }

    @Test
    void atualizarDeveAlterarSomenteCamposInformados() {
        Colaborador alteracao = new Colaborador();
        alteracao.setId(salvo.getId());
        alteracao.setNome("Maria Souza");
        alteracao.setNomeSocial(" ");
        alteracao.setCpf(new Cpf(TrabalhadorFixture.OUTRO_CPF));
        alteracao.setRg(new Rg(null, "SSP-DF", null));
        alteracao.setPisPasep(new PisPasep("17082374656"));
        Filiacao filiacao = new Filiacao();
        filiacao.setPai("Pedro");
        alteracao.setFiliacao(filiacao);
        alteracao.setContatos(new Contatos(null, null, "61999990000", ""));
        Endereco endereco = new Endereco();
        endereco.setCidade("Brasília");
        endereco.setUf("DF");
        alteracao.setEndereco(endereco);
        Documentos documentos = new Documentos();
        documentos.setCnhNumero("999");
        alteracao.setDocumentos(documentos);
        alteracao.setStatus(Status.INATIVO);

        Colaborador atualizado = gateway.atualizar(alteracao);

        assertThat(atualizado.getNome()).isEqualTo("Maria Souza");
        assertThat(atualizado.getNomeSocial()).isEqualTo("Maria");
        assertThat(atualizado.getCpf().getCpf()).isEqualTo(TrabalhadorFixture.OUTRO_CPF);
        assertThat(atualizado.getRg().getNumero()).isEqualTo("123456789");
        assertThat(atualizado.getRg().getOrgaoEmissor()).isEqualTo("SSP-DF");
        assertThat(atualizado.getPisPasep().getPisPasep()).isEqualTo("17082374656");
        assertThat(atualizado.getFiliacao().getMae()).isEqualTo("Ana da Silva");
        assertThat(atualizado.getFiliacao().getPai()).isEqualTo("Pedro");
        assertThat(atualizado.getContatos().getCelular()).isEqualTo("61999990000");
        assertThat(atualizado.getContatos().getTelefone()).isEqualTo("1133330000");
        assertThat(atualizado.getEndereco().getCidade()).isEqualTo("Brasília");
        assertThat(atualizado.getEndereco().getLogradouro()).isEqualTo("Praça da Sé");
        assertThat(atualizado.getDocumentos().getCnhNumero()).isEqualTo("999");
        assertThat(atualizado.getDocumentos().getCtpsNumero()).isEqualTo("1234567");
        assertThat(atualizado.getDataNascimento()).isEqualTo(salvo.getDataNascimento());
        assertThat(atualizado.getStatus()).isEqualTo(Status.INATIVO);
    }

    @Test
    void atualizarSemObjetosAninhadosDeveManterValores() {
        Colaborador alteracao = new Colaborador();
        alteracao.setId(salvo.getId());

        Colaborador atualizado = gateway.atualizar(alteracao);

        assertThat(atualizado.getCpf().getCpf()).isEqualTo(TrabalhadorFixture.CPF);
        assertThat(atualizado.getEndereco().getCidade()).isEqualTo("São Paulo");
        assertThat(atualizado.getStatus()).isEqualTo(Status.ATIVO);
    }

    @Test
    void atualizarInexistenteDeveLancar404() {
        Colaborador alteracao = new Colaborador();
        alteracao.setId("665f1c2e8a1b2c3d4e5f0000");

        assertThatThrownBy(() -> gateway.atualizar(alteracao)).isInstanceOf(EntidadeNotFoundException.class);
    }

    @Test
    void cpfDeveSerUnicoERemocaoDeveApagar() {
        assertThat(gateway.existePorCpf(TrabalhadorFixture.CPF)).isTrue();
        assertThat(gateway.existePorCpfEIdDiferente(TrabalhadorFixture.CPF, salvo.getId())).isFalse();
        assertThat(gateway.existePorCpfEIdDiferente(TrabalhadorFixture.CPF, "665f1c2e8a1b2c3d4e5f0000")).isTrue();
        Colaborador duplicado = TrabalhadorFixture.colaborador();
        duplicado.setId(null);
        assertThatThrownBy(() -> gateway.salvar(duplicado)).isInstanceOf(DuplicateKeyException.class);

        gateway.removerPorId(salvo.getId());

        assertThat(gateway.buscarPorId(salvo.getId())).isEmpty();
        assertThat(gateway.existePorCpf(TrabalhadorFixture.CPF)).isFalse();
    }

    @Test
    void cadastroDeveSerSalvoBuscadoERemovido() {
        CadastroColaborador cadastro = cadastroGateway.salvar(CadastroColaborador.criar());

        assertThat(cadastroGateway.buscarPorId(cadastro.getId()))
                .hasValueSatisfying(encontrado -> assertThat(encontrado.getColaborador()).isNotNull());

        cadastroGateway.removerPorId(cadastro.getId());

        assertThat(cadastroGateway.buscarPorId(cadastro.getId())).isEmpty();
    }
}
