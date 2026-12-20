package br.com.devsombrero.dfponto.srv.vinculo.domain.mapper;

import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VinculoMapperTest {

    @Test
    void deveConverterTodosOsCampos() {
        Vinculo vinculo = VinculoFixture.vinculoSalvo().desligar(VinculoFixture.ADMISSAO, "Fim");
        RetornoVinculo retorno = VinculoMapper.toResponse(vinculo);
        assertThat(retorno).usingRecursiveComparison().isEqualTo(vinculo);
    }
}
