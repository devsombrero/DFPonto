import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import {
  AcaoLinha,
  CabecalhoPagina,
  Coluna,
  dataLocal,
  Notificacao,
  TabelaRecurso,
} from '@dfponto/shared';
import { forkJoin } from 'rxjs';
import { ColaboradorApi, EmpresaApi, VinculoApi } from '../api';
import { Desligamento, Vinculo } from '../modelos';
import { DialogoDesligamento } from './dialogo-desligamento';

@Component({
  selector: 'dfp-lista-vinculos',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina
      titulo="Vínculos"
      descricao="Contratos CLT entre colaborador e empregador."
    >
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Novo vínculo</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso [fonte]="api" [colunas]="colunas()" [acoes]="acoes" nomeItem="vínculo" />
  `,
})
export class ListaVinculos {
  protected readonly api = inject(VinculoApi);
  private readonly dialogo = inject(MatDialog);
  private readonly notificacao = inject(Notificacao);
  private readonly datas = inject(DatePipe);
  private readonly tabela = viewChild.required(TabelaRecurso<Vinculo>);

  private readonly nomes = signal<Record<string, string>>({});

  protected readonly colunas = computed<Coluna<Vinculo>[]>(() => {
    const nomes = this.nomes();
    return [
      { chave: 'matricula', titulo: 'Matrícula', valor: (v) => v.matricula },
      {
        chave: 'colaborador',
        titulo: 'Colaborador',
        valor: (v) => nomes[v.trabalhadorId] ?? v.trabalhadorId,
      },
      { chave: 'empresa', titulo: 'Empresa', valor: (v) => nomes[v.empresaId] ?? v.empresaId },
      { chave: 'tipo', titulo: 'Contrato', valor: (v) => v.tipoContrato },
      {
        chave: 'admissao',
        titulo: 'Admissão',
        valor: (v) => this.datas.transform(dataLocal(v.dataAdmissao), 'dd/MM/yyyy'),
      },
      { chave: 'status', titulo: 'Status', valor: (v) => v.status },
    ];
  });

  protected readonly acoes: AcaoLinha<Vinculo>[] = [
    {
      icone: 'person_remove',
      rotulo: 'Desligar',
      visivel: (v) => v.status !== 'DESLIGADO',
      executar: (v) => this.desligar(v),
    },
  ];

  constructor() {
    forkJoin([inject(ColaboradorApi).listar(0, 100), inject(EmpresaApi).listar(0, 100)]).subscribe({
      next: ([colaboradores, empresas]) =>
        this.nomes.set(
          Object.fromEntries([
            ...colaboradores.conteudo.map((c) => [c.id, c.nome]),
            ...empresas.conteudo.map((e) => [e.id, e.nomeFantasia || e.razaoSocial]),
          ]),
        ),
      error: () => this.nomes.set({}),
    });
  }

  private desligar(vinculo: Vinculo): void {
    this.dialogo
      .open<DialogoDesligamento, unknown, Desligamento>(DialogoDesligamento, { width: '440px' })
      .afterClosed()
      .subscribe((desligamento) => {
        if (!desligamento) {
          return;
        }
        this.api.desligar(vinculo.id, desligamento).subscribe({
          next: () => {
            this.notificacao.sucesso('Vínculo desligado');
            this.tabela().carregar();
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }
}
