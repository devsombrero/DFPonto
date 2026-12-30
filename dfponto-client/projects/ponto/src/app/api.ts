import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { API_URL, Pagina, parametros, RecursoApi } from '@dfponto/shared';
import { forkJoin, map, Observable } from 'rxjs';
import {
  Apuracao,
  Colaborador,
  Empresa,
  Extrato,
  FiltroPeriodo,
  Lancamento,
  Marcacao,
  NovaMarcacao,
  NovoLancamento,
  Saldo,
  Vinculo,
} from './modelos';

@Injectable({ providedIn: 'root' })
export class MarcacaoApi extends RecursoApi<Marcacao, NovaMarcacao> {
  constructor() {
    super('marcacoes');
  }

  desconsiderar(id: string, justificativa: string): Observable<Marcacao> {
    return this.http.patch<Marcacao>(`${this.url}/${id}/desconsideracao`, { justificativa });
  }
}

@Injectable({ providedIn: 'root' })
export class ApuracaoApi extends RecursoApi<Apuracao> {
  constructor() {
    super('apuracoes');
  }

  reprocessar(periodo: Required<FiltroPeriodo>): Observable<Apuracao[]> {
    return this.http.post<Apuracao[]>(`${this.url}/reprocessamento`, periodo);
  }
}

@Injectable({ providedIn: 'root' })
export class BancoHorasApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${inject(API_URL)}/api/v1/banco-horas`;

  extrato(periodo: Required<FiltroPeriodo>): Observable<Extrato> {
    return this.http.get<Extrato>(`${this.url}/extrato`, { params: parametros({ ...periodo }) });
  }

  saldo(vinculoId: string): Observable<Saldo> {
    return this.http.get<Saldo>(`${this.url}/saldo`, { params: parametros({ vinculoId }) });
  }

  lancar(lancamento: NovoLancamento): Observable<Lancamento> {
    return this.http.post<Lancamento>(`${this.url}/lancamentos`, lancamento);
  }

  remover(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/lancamentos/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class VinculoApi extends RecursoApi<Vinculo> {
  constructor() {
    super('vinculos');
  }
}

@Injectable({ providedIn: 'root' })
export class EmpresaApi extends RecursoApi<Empresa> {
  constructor() {
    super('empresas');
  }
}

/** O msTrabalhador pagina com `pagina` e `tamanho` e devolve `totalConteudo`. */
@Injectable({ providedIn: 'root' })
export class ColaboradorApi extends RecursoApi<Colaborador> {
  constructor() {
    super('colaboradores');
  }

  override listar(paginaAtual = 0, tamanhoPagina = 10): Observable<Pagina<Colaborador>> {
    const params = parametros({ pagina: paginaAtual, tamanho: tamanhoPagina });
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
}

interface PaginaTrabalhador {
  conteudo: Colaborador[];
  paginaAtual: number;
  totalPaginas: number;
  totalConteudo: number;
}

export interface OpcaoVinculo {
  id: string;
  rotulo: string;
  status: Vinculo['status'];
}

/** A mesma matrícula pode existir em empresas diferentes, então o rótulo leva colaborador e empresa. */
@Injectable({ providedIn: 'root' })
export class OpcoesVinculo {
  private readonly vinculos = inject(VinculoApi);
  private readonly colaboradores = inject(ColaboradorApi);
  private readonly empresas = inject(EmpresaApi);

  carregar(): Observable<OpcaoVinculo[]> {
    return forkJoin([
      this.vinculos.listar(0, 100),
      this.colaboradores.listar(0, 100),
      this.empresas.listar(0, 100),
    ]).pipe(
      map(([vinculos, colaboradores, empresas]) => {
        const nomes = new Map<string, string>([
          ...colaboradores.conteudo.map((c): [string, string] => [c.id, c.nome]),
          ...empresas.conteudo.map((e): [string, string] => [
            e.id,
            e.nomeFantasia || e.razaoSocial,
          ]),
        ]);
        return vinculos.conteudo.map((v) => ({
          id: v.id,
          status: v.status,
          rotulo: [
            nomes.get(v.trabalhadorId) ?? v.trabalhadorId,
            nomes.get(v.empresaId) ?? v.empresaId,
            `Matrícula ${v.matricula}`,
          ].join(' · '),
        }));
      }),
    );
  }
}
