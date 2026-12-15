package br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaDocument;
import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Endereco;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmpresaDocumentTest {

    @Test
    void fromDomainEToDomainDevemSerSimetricos() {
        Empresa empresa = EmpresaFixture.empresaSalva();

        EmpresaDocument document = EmpresaDocument.fromDomain(empresa);

        assertThat(document.id()).isEqualTo(empresa.id());
        assertThat(document.dataCriacao()).isEqualTo(empresa.dataCriacao());
        assertThat(EmpresaDocument.toDomain(document)).isEqualTo(empresa);
    }

    @Test
    void atualizarDeveSubstituirApenasValoresPreenchidos() {
        EmpresaDocument original = EmpresaDocument.fromDomain(EmpresaFixture.empresaSalva());
        Endereco novoEndereco = new Endereco("Av. Brasil", "1", "Sala 9", "Jardim", "Rio de Janeiro", "RJ", "20000000");
        Empresa alteracao = new Empresa("Nova Razão", null, "", "   ", "novo@dfponto.com",
                null, novoEndereco, StatusEmpresa.INATIVA);

        EmpresaDocument atualizado = original.atualizar(alteracao);

        assertThat(atualizado.id()).isEqualTo(original.id());
        assertThat(atualizado.razaoSocial()).isEqualTo("Nova Razão");
        assertThat(atualizado.nomeFantasia()).isEqualTo(original.nomeFantasia());
        assertThat(atualizado.cnpj()).isEqualTo(original.cnpj());
        assertThat(atualizado.inscricaoEstadual()).isEqualTo(original.inscricaoEstadual());
        assertThat(atualizado.email()).isEqualTo("novo@dfponto.com");
        assertThat(atualizado.telefone()).isEqualTo(original.telefone());
        assertThat(atualizado.endereco()).isEqualTo(novoEndereco);
        assertThat(atualizado.status()).isEqualTo(StatusEmpresa.INATIVA);
        assertThat(atualizado.dataCriacao()).isEqualTo(original.dataCriacao());
        assertThat(atualizado.dataAtualizacao()).isEqualTo(original.dataAtualizacao());
    }

    @Test
    void atualizarSemEnderecoEStatusDeveManterOsAtuais() {
        EmpresaDocument original = EmpresaDocument.fromDomain(EmpresaFixture.empresaSalva());
        Empresa alteracao = new Empresa(null, null, null, null, null, null, null, null);

        assertThat(original.atualizar(alteracao)).isEqualTo(original);
    }

    @Test
    void atualizarComEnderecoParcialDeveManterOsDemaisCampos() {
        EmpresaDocument original = EmpresaDocument.fromDomain(EmpresaFixture.empresaSalva());
        Endereco somenteCep = new Endereco(null, null, null, null, null, null, "20000000");
        Empresa alteracao = new Empresa(null, null, null, null, null, null, somenteCep, null);

        Endereco endereco = original.atualizar(alteracao).endereco();

        assertThat(endereco.cep()).isEqualTo("20000000");
        assertThat(endereco.logradouro()).isEqualTo("Rua das Flores");
        assertThat(endereco.numero()).isEqualTo("100");
        assertThat(endereco.complemento()).isEqualTo("Sala 2");
        assertThat(endereco.bairro()).isEqualTo("Centro");
        assertThat(endereco.cidade()).isEqualTo("São Paulo");
        assertThat(endereco.uf()).isEqualTo("SP");
    }

    @Test
    void atualizarSemEnderecoAtualDeveUsarONovo() {
        Empresa semEndereco = new Empresa("Razão", null, EmpresaFixture.CNPJ, null, "a@b.com", "1", null, null);
        EmpresaDocument original = EmpresaDocument.fromDomain(semEndereco);
        Empresa alteracao = new Empresa(null, null, null, null, null, null, EmpresaFixture.endereco(), null);

        assertThat(original.atualizar(alteracao).endereco()).isEqualTo(EmpresaFixture.endereco());
    }
}
