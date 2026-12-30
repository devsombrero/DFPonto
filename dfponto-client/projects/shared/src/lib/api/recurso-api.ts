import { HttpClient, HttpParams } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api-config';
import { Filtros, Pagina } from './pagina';

/** Cliente REST de um recurso exposto pelo gateway em `/api/v1/<caminho>`. */
export class RecursoApi<T, C = Partial<T>, A = Partial<T>> {
  protected readonly http = inject(HttpClient);
  protected readonly url: string;

  constructor(caminho: string) {
    this.url = `${inject(API_URL)}/api/v1/${caminho}`;
  }

  listar(paginaAtual = 0, tamanhoPagina = 10, filtros: Filtros = {}): Observable<Pagina<T>> {
    return this.http.get<Pagina<T>>(this.url, {
      params: parametros({ ...filtros, paginaAtual, tamanhoPagina }),
    });
  }

  buscar(id: string): Observable<T> {
    return this.http.get<T>(`${this.url}/${id}`);
  }

  cadastrar(corpo: C): Observable<T> {
    return this.http.post<T>(this.url, corpo);
  }

  atualizar(id: string, corpo: A): Observable<T> {
    return this.http.patch<T>(`${this.url}/${id}`, corpo);
  }

  excluir(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

export function parametros(filtros: Filtros): HttpParams {
  let params = new HttpParams();
  for (const [chave, valor] of Object.entries(filtros)) {
    if (valor !== null && valor !== undefined && valor !== '') {
      params = params.set(chave, String(valor));
    }
  }
  return params;
}
