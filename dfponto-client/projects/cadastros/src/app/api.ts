import { HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Filtros, Pagina, parametros, RecursoApi } from '@dfponto/shared';
import { map, Observable } from 'rxjs';
import {
  Cargo,
  Colaborador,
  Departamento,
  Desligamento,
  Empresa,
  RetornoEtapa,
  Vinculo,
} from './modelos';

@Injectable({ providedIn: 'root' })
export class EmpresaApi extends RecursoApi<Empresa> {
  constructor() {
    super('empresas');
  }
}

@Injectable({ providedIn: 'root' })
export class CargoApi extends RecursoApi<Cargo> {
  constructor() {
    super('cargos');
  }
}

@Injectable({ providedIn: 'root' })
export class DepartamentoApi extends RecursoApi<Departamento> {
  constructor() {
    super('departamentos');
  }
}

@Injectable({ providedIn: 'root' })
export class VinculoApi extends RecursoApi<Vinculo> {
  constructor() {
    super('vinculos');
  }

  desligar(id: string, corpo: Desligamento): Observable<Vinculo> {
    return this.http.patch<Vinculo>(`${this.url}/${id}/desligamento`, corpo);
  }
}

export type EtapaColaborador =
  'dados-pessoais' | 'contatos' | 'enderecos' | 'documentos' | 'finalizacao';

/** O msTrabalhador devolve o total em `totalConteudo`. */
interface PaginaTrabalhador {
  conteudo: Colaborador[];
  paginaAtual: number;
  totalPaginas: number;
  totalConteudo: number;
}

@Injectable({ providedIn: 'root' })
export class ColaboradorApi extends RecursoApi<Colaborador> {
  constructor() {
    super('colaboradores');
  }

  /** O msTrabalhador pagina com `pagina` e `tamanho`, e filtra por nome, CPF e RG. */
  override listar(
    paginaAtual = 0,
    tamanhoPagina = 10,
    filtros: Filtros = {},
  ): Observable<Pagina<Colaborador>> {
    const params: HttpParams = parametros({
      ...filtros,
      pagina: paginaAtual,
      tamanho: tamanhoPagina,
    });
    return this.http.get<PaginaTrabalhador>(this.url, { params }).pipe(
      map((pagina) => ({
        conteudo: pagina.conteudo,
        paginaAtual: pagina.paginaAtual,
        tamanhoPagina,
        totalPaginas: pagina.totalPaginas,
        totalElementos: pagina.totalConteudo,
      })),
    );
  }

  iniciarCadastro(): Observable<RetornoEtapa> {
    return this.http.post<RetornoEtapa>(this.url, {});
  }

  registrarEtapa(
    etapa: EtapaColaborador,
    corpo: { cadastroId: string; [campo: string]: unknown },
  ): Observable<RetornoEtapa> {
    return this.http.patch<RetornoEtapa>(`${this.url}/${etapa}`, corpo);
  }
}
