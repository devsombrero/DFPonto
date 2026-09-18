package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Rg;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuscarColaboradesViaFiltroUseCaseImplTest {

    private ColaboradorGateway colaboradorGateway;

    private BuscarColaboradesViaFiltroUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        colaboradorGateway = mock(ColaboradorGateway.class);

        useCase = new BuscarColaboradesViaFiltroUseCaseImpl(
                colaboradorGateway
        );
    }

    @Test
    void deveBuscarColaboradoresViaFiltros() {

        RequisicaoFiltroColaborador requisicao =
                new RequisicaoFiltroColaborador(
                        "TENANT-01",
                        "COLAB-01",
                        "João Silva",
                        new Cpf("12345678901"),
                        new Rg("1234567", "SSP", "PE"),
                        0,
                        10
                );

        Paginado<Colaborador> retornoEsperado =
                new Paginado<>(
                        List.of(),
                        0,
                        0,
                        0,
                        10
                );

        when(colaboradorGateway.buscarPorFiltros(requisicao))
                .thenReturn(retornoEsperado);

        Paginado<Colaborador> resultado =
                useCase.buscar(requisicao);

        assertNotNull(resultado);
        assertEquals(retornoEsperado, resultado);

        ArgumentCaptor<RequisicaoFiltroColaborador> captor =
                ArgumentCaptor.forClass(RequisicaoFiltroColaborador.class);

        verify(colaboradorGateway, times(1))
                .buscarPorFiltros(captor.capture());

        RequisicaoFiltroColaborador requisicaoCapturada =
                captor.getValue();

        assertEquals(
                requisicao.tenantId(),
                requisicaoCapturada.tenantId()
        );

        assertEquals(
                requisicao.colaboradorId(),
                requisicaoCapturada.colaboradorId()
        );

        assertEquals(
                requisicao.nome(),
                requisicaoCapturada.nome()
        );

        assertEquals(
                requisicao.cpf(),
                requisicaoCapturada.cpf()
        );

        assertEquals(
                requisicao.rg(),
                requisicaoCapturada.rg()
        );

        assertEquals(
                requisicao.pagina(),
                requisicaoCapturada.pagina()
        );

        assertEquals(
                requisicao.tamanho(),
                requisicaoCapturada.tamanho()
        );
    }
}