package br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.mapper;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ColaboradorMapperTest {

    @Test
    void valoresNulosDevemResultarEmNulo() {
        assertThat(ColaboradorMapper.toEntity(null)).isNull();
        assertThat(ColaboradorMapper.toDomain(null)).isNull();
    }
}
