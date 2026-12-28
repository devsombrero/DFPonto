import { inject, Injectable } from '@angular/core';
import { Pagina, parametros, RecursoApi } from '@dfponto/shared';
import { forkJoin, map, Observable } from 'rxjs';
import { Afastamento, Colaborador, Empresa, Ferias, Vinculo } from './modelos';

@Injectable({ providedIn: 'root' })
export class AfastamentoApi extends RecursoApi<Afastamento> {
  constructor() {
    super('afastamentos');
  }

  cancelar(id: string, motivo: string): Observable<Afastamento> {
    return this.http.patch<Afastamento>(`${this.url}/${id}/cancelamento`, { motivo });
  }
}

@Injectable({ providedIn: 'root' })
export class FeriasApi extends RecursoApi<Ferias> {
  constructor() {
    super('ferias');
  }

  cancelar(id: string, motivo: string): Observable<Ferias> {
    return this.http.patch<Ferias>(`${this.url}/${id}/cancelamento`, { motivo });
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
