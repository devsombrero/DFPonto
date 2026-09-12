package br.com.devsombrero.dfpontos.srv.trabalhador.config;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.FinalizarCadastroColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.RegistrarContatosColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.RegistrarDadosPessoaisColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.RegistrarDocumentosColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.RegistrarEnderecoColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase.StartCadastroColaboradorUseCaseImpl;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.FinalizarCadastroColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarContatosColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDadosPessoaisColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDocumentosColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarEnderecoColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.StartCadastroColaboradorUseCase;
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
}