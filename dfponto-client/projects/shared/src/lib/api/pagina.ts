export interface Pagina<T> {
  conteudo: T[];
  paginaAtual: number;
  tamanhoPagina: number;
  totalPaginas: number;
  totalElementos: number;
}

export interface ErroApi {
  timestamp: string;
  status: number;
  erro: string;
  mensagem: string;
  path: string;
  detalhes?: string[];
}

export type Filtros = Record<string, string | number | boolean | null | undefined>;
