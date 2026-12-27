import { HttpErrorResponse } from '@angular/common/http';
import { ErroApi } from './pagina';

export function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) {
      return 'Não foi possível falar com o gateway. Verifique se ele está no ar.';
    }
    const corpo = erro.error as Partial<ErroApi> | null;
    if (corpo?.detalhes?.length) {
      return corpo.detalhes.join('; ');
    }
    if (corpo?.mensagem) {
      return corpo.mensagem;
    }
    return `Erro ${erro.status} ao chamar a API`;
  }
  return 'Erro inesperado';
}
