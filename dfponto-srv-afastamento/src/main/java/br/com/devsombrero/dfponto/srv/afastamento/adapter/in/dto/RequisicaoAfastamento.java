package br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto;

import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(name = "RequisicaoAfastamento", description = "Licença, atestado ou outro afastamento de um vínculo")
public record RequisicaoAfastamento(
        @Schema(description = "Usado apenas no cadastro; na atualização, se enviado, deve ser o mesmo vínculo.")
        @NotBlank(groups = Cadastro.class, message = "Vínculo é obrigatório")
        String vinculoId,

        @NotNull(groups = Cadastro.class, message = "Tipo é obrigatório")
        TipoAfastamento tipo,

        @NotNull(groups = Cadastro.class, message = "Data de início é obrigatória")
        LocalDate dataInicio,

        @Schema(description = "Opcional apenas para AUXILIO_DOENCA, ACIDENTE_TRABALHO e SERVICO_MILITAR.")
        LocalDate dataFim,

        @Schema(description = "CID-10 opcional, por exemplo J11 ou J11.1", example = "J11")
        @Pattern(regexp = "[A-Z][0-9]{2}(\\.[0-9])?", message = "CID inválido")
        String cid,

        @Size(max = 500, message = "Observação deve ter no máximo 500 caracteres")
        String observacao
) {

    public Afastamento toDomain() {
        return new Afastamento(vinculoId, tipo, dataInicio, dataFim, cid, observacao);
    }
}
