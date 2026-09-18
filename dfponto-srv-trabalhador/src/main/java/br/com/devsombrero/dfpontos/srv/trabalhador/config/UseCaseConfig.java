package br.com.devsombrero.dfpontos.srv.trabalhador.config;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
            final CadastroColaboradorGateway gateway
    ) {
        return new RegistrarDadosPessoaisColaboradorUseCaseImpl(gateway);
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
            final ColaboradorGateway colaboradorGateway
    ) {
        return new FinalizarCadastroColaboradorUseCaseImpl(
                cadastroGateway,
                colaboradorGateway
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
}