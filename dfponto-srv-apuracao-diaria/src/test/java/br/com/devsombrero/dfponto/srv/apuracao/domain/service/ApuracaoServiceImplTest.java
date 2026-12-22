package br.com.devsombrero.dfponto.srv.apuracao.domain.service;

import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.BuscarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.application.port.in.apuracao.ReprocessarApuracaoInputPort;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApuracaoServiceImplTest {

    @Mock private BuscarApuracaoInputPort buscar;
    @Mock private ReprocessarApuracaoInputPort reprocessar;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        RetornoApuracao retorno = ApuracaoFixture.retornoApuracao();
        Paginado<RetornoApuracao> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        when(buscar.buscarPorId(ApuracaoFixture.ID)).thenReturn(retorno);
        when(buscar.buscarPorData(VINCULO_ID, DATA)).thenReturn(retorno);
        when(buscar.buscarPorVinculo(VINCULO_ID, DATA, DATA, 10, 0)).thenReturn(pagina);
        when(reprocessar.reprocessar(VINCULO_ID, DATA, DATA)).thenReturn(List.of(retorno));
        ApuracaoServiceImpl service = new ApuracaoServiceImpl(buscar, reprocessar);

        assertThat(service.buscarPorId(ApuracaoFixture.ID)).isEqualTo(retorno);
        assertThat(service.buscarPorData(VINCULO_ID, DATA)).isEqualTo(retorno);
        assertThat(service.buscarPorVinculo(VINCULO_ID, DATA, DATA, 10, 0)).isEqualTo(pagina);
        assertThat(service.reprocessar(VINCULO_ID, DATA, DATA)).containsExactly(retorno);
    }
}
