package br.com.devsombrero.dfponto.srv.trabalhador.config;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.*;

@Configuration
public class UseCaseConfig {

    @Bean
    public StartCadastroColaboradorUseCase startCadastroColaboradorUseCase(
            final CadastroColaboradorGateway gateway
    ) {
        return new StartCadastroColaboradorUseCaseImpl(gateway);
    }

    @Bean
    public RegistrarDadosPessoaisColaboradorUseCase registrarDadosPessoaisColaboradorUseCase(
            final CadastroColaboradorGateway gateway,
            final ColaboradorGateway colaboradorGateway
    ) {
        return new RegistrarDadosPessoaisColaboradorUseCaseImpl(gateway, colaboradorGateway);
    }

    @Bean
    public RegistrarContatosColaboradorUseCase registrarContatosColaboradorUseCase(
            final CadastroColaboradorGateway gateway
    ) {
        return new RegistrarContatosColaboradorUseCaseImpl(gateway);
    }

    @Bean
    public RegistrarEnderecoColaboradorUseCase registrarEnderecoColaboradorUseCase(
            final CadastroColaboradorGateway gateway
    ) {
        return new RegistrarEnderecoColaboradorUseCaseImpl(gateway);
    }

    @Bean
    public RegistrarDocumentosColaboradorUseCase registrarDocumentosColaboradorUseCase(
            final CadastroColaboradorGateway gateway
    ) {
        return new RegistrarDocumentosColaboradorUseCaseImpl(gateway);
    }

    @Bean
    public FinalizarCadastroColaboradorUseCase finalizarCadastroColaboradorUseCase(
            final CadastroColaboradorGateway cadastroGateway,
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        return new FinalizarCadastroColaboradorUseCaseImpl(
                cadastroGateway,
                colaboradorGateway,
                eventoOutputPort,
                logger
        );
    }

    @Bean
    public BuscarColaboradoresViaFiltrosUseCase buscarColaboradoresViaFiltrosUseCase(
            final ColaboradorGateway colaboradorGateway
    ) {
        return new BuscarColaboradesViaFiltroUseCaseImpl(
                colaboradorGateway
        );
    }

    @Bean
    public BuscarColaboradorPorIdUseCase buscarColaboradorPorIdUseCase(
            final ColaboradorGateway colaboradorGateway
    ) {
        return new BuscarColaboradorPorIdUseCaseImpl(colaboradorGateway);
    }

    @Bean
    public AtualizarColaboradorUseCase atualizarColaboradorUseCase(
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        return new AtualizarColaboradorUseCaseImpl(colaboradorGateway, eventoOutputPort, logger);
    }

    @Bean
    public ApagarColaboradorUseCase apagarColaboradorUseCase(
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        return new ApagarColaboradorUseCaseImpl(colaboradorGateway, eventoOutputPort, logger);
    }
}