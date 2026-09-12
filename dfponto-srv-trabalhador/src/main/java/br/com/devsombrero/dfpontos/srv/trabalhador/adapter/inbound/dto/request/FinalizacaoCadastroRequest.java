package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request;

public record FinalizacaoCadastroRequest(
        String cadastroId,
        String urlFoto
) {
}