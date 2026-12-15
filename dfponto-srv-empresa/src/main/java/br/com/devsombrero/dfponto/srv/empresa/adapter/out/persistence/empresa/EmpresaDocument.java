package br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa;

import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Endereco;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

import static br.com.devsombrero.dfponto.srv.empresa.utils.PersistenceUtils.valorOuAtual;

@Document("empresas")
public record EmpresaDocument(
        @Id
        String id,
        String razaoSocial,
        String nomeFantasia,
        @Indexed(unique = true)
        String cnpj,
        String inscricaoEstadual,
        String email,
        String telefone,
        Endereco endereco,
        StatusEmpresa status,
        @CreatedDate
        LocalDateTime dataCriacao,
        @LastModifiedDate
        LocalDateTime dataAtualizacao
) {

    public static EmpresaDocument fromDomain(Empresa empresa) {
        return new EmpresaDocument(
                empresa.id(),
                empresa.razaoSocial(),
                empresa.nomeFantasia(),
                empresa.cnpj(),
                empresa.inscricaoEstadual(),
                empresa.email(),
                empresa.telefone(),
                empresa.endereco(),
                empresa.status(),
                empresa.dataCriacao(),
                empresa.dataAtualizacao()
        );
    }

    public static Empresa toDomain(EmpresaDocument document) {
        return new Empresa(
                document.id(),
                document.razaoSocial(),
                document.nomeFantasia(),
                document.cnpj(),
                document.inscricaoEstadual(),
                document.email(),
                document.telefone(),
                document.endereco(),
                document.status(),
                document.dataCriacao(),
                document.dataAtualizacao()
        );
    }

    public EmpresaDocument atualizar(Empresa empresa) {
        return new EmpresaDocument(
                this.id,
                valorOuAtual(this.razaoSocial, empresa.razaoSocial()),
                valorOuAtual(this.nomeFantasia, empresa.nomeFantasia()),
                valorOuAtual(this.cnpj, empresa.cnpj()),
                valorOuAtual(this.inscricaoEstadual, empresa.inscricaoEstadual()),
                valorOuAtual(this.email, empresa.email()),
                valorOuAtual(this.telefone, empresa.telefone()),
                mesclarEndereco(this.endereco, empresa.endereco()),
                valorOuAtual(this.status, empresa.status()),
                this.dataCriacao,
                this.dataAtualizacao
        );
    }

    private static Endereco mesclarEndereco(Endereco atual, Endereco novo) {
        if (novo == null || atual == null) {
            return valorOuAtual(atual, novo);
        }

        return new Endereco(
                valorOuAtual(atual.logradouro(), novo.logradouro()),
                valorOuAtual(atual.numero(), novo.numero()),
                valorOuAtual(atual.complemento(), novo.complemento()),
                valorOuAtual(atual.bairro(), novo.bairro()),
                valorOuAtual(atual.cidade(), novo.cidade()),
                valorOuAtual(atual.uf(), novo.uf()),
                valorOuAtual(atual.cep(), novo.cep())
        );
    }
}
