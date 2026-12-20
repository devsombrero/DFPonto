package br.com.devsombrero.dfponto.srv.trabalhador.support;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EstadoCivil;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Sexo;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Contatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Documentos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Endereco;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Filiacao;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Rg;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class TrabalhadorFixture {

    public static final String ID = "665f1c2e8a1b2c3d4e5f6a7b";
    public static final String CADASTRO_ID = "665f1c2e8a1b2c3d4e5f6a00";
    public static final String NOME = "Maria da Silva";
    public static final String CPF = "52998224725";
    public static final String OUTRO_CPF = "11144477735";
    public static final String PIS = "12034567899";
    public static final LocalDateTime DATA = LocalDateTime.of(2026, 1, 10, 8, 0);

    private TrabalhadorFixture() {
    }

    public static Colaborador colaborador() {
        Colaborador colaborador = new Colaborador();
        colaborador.setId(ID);
        colaborador.setTenantId("tenant-1");
        colaborador.setMatricula("0001");
        colaborador.setNome(NOME);
        colaborador.setNomeSocial("Maria");
        colaborador.setCpf(new Cpf(CPF));
        colaborador.setRg(new Rg("123456789", "SSP", "SP"));
        colaborador.setPisPasep(new PisPasep(PIS));
        colaborador.setDataNascimento(LocalDate.of(1990, 5, 20));
        colaborador.setSexo(Sexo.F);
        colaborador.setEstadoCivil(EstadoCivil.SOLTEIRO);
        colaborador.setNacionalidade("Brasileira");
        colaborador.setFiliacao(filiacao());
        colaborador.setContatos(new Contatos("maria@empresa.com", "maria@email.com", "11999990000", "1133330000"));
        colaborador.setEndereco(endereco());
        colaborador.setDocumentos(documentos());
        colaborador.setFotoPerfil("https://foto/maria.jpg");
        colaborador.setStatus(Status.ATIVO);
        colaborador.setCreatedAt(DATA);
        colaborador.setUpdatedAt(DATA);
        return colaborador;
    }

    public static RetornoColaborador retornoColaborador() {
        return RetornoColaboradorMapper.toResponse(colaborador());
    }

    public static Filiacao filiacao() {
        Filiacao filiacao = new Filiacao();
        filiacao.setMae("Ana da Silva");
        filiacao.setPai("José da Silva");
        return filiacao;
    }

    public static Endereco endereco() {
        Endereco endereco = new Endereco();
        endereco.setCep("01001000");
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("100");
        endereco.setComplemento("Sala 1");
        endereco.setBairro("Sé");
        endereco.setCidade("São Paulo");
        endereco.setUf("SP");
        return endereco;
    }

    public static Documentos documentos() {
        Documentos documentos = new Documentos();
        documentos.setCtpsNumero("1234567");
        documentos.setCtpsSerie("0001");
        documentos.setCnhNumero("12345678900");
        documentos.setReservista("R123");
        documentos.setTituloEleitor("123456789012");
        return documentos;
    }
}
