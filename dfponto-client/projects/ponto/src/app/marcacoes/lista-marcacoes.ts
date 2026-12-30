import { DatePipe } from '@angular/common';
import { Component, inject, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import {
  AcaoLinha,
  CabecalhoPagina,
  Coluna,
  FonteTabela,
  Notificacao,
  TabelaRecurso,
} from '@dfponto/shared';
import { of } from 'rxjs';
import { MarcacaoApi } from '../api';
import { DadosJustificativa, DialogoJustificativa } from '../dialogo-justificativa';
import { FiltroPeriodoVinculo } from '../filtro-periodo';
import { FiltroPeriodo, Marcacao } from '../modelos';
import { DadosMarcacao, DialogoMarcacao } from './dialogo-marcacao';

@Component({
  selector: 'dfp-lista-marcacoes',
  imports: [MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso, FiltroPeriodoVinculo],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina
      titulo="Marcações"
      descricao="Batidas do vínculo com NSR. Batidas não são editadas nem excluídas: uma errada é desconsiderada e corrigida com um AJUSTE."
    >
      <button mat-flat-button [disabled]="!filtro().vinculoId" (click)="registrar()">
        <mat-icon>add</mat-icon> Registrar marcação
      </button>
    </dfp-cabecalho-pagina>
    <dfp-filtro-periodo [(filtro)]="filtro" />
    @if (filtro().vinculoId) {
      <dfp-tabela-recurso
        [fonte]="fonte"
        [colunas]="colunas"
        [filtros]="{ ...filtro() }"
        [acoes]="acoes"
        [editavel]="false"
        [excluivel]="false"
        nomeItem="marcação"
      />
    } @else {
      <p>Escolha um vínculo para ver as marcações.</p>
    }
  `,
})
export class ListaMarcacoes {
  private readonly api = inject(MarcacaoApi);
  private readonly dialogo = inject(MatDialog);
  private readonly notificacao = inject(Notificacao);
  private readonly datas = inject(DatePipe);
  private readonly tabela = viewChild(TabelaRecurso<Marcacao>);

  protected readonly filtro = signal<FiltroPeriodo>({ vinculoId: '' });
  /** O msMarcacaoPonto exige `vinculoId`; sem ele a tabela nem é exibida. */
  protected readonly fonte: FonteTabela<Marcacao> = {
    listar: (pagina, tamanho, filtros) =>
      filtros?.['vinculoId']
        ? this.api.listar(pagina, tamanho, filtros)
        : of({
            conteudo: [],
            paginaAtual: 0,
            tamanhoPagina: tamanho,
            totalPaginas: 0,
            totalElementos: 0,
          }),
  };
  protected readonly colunas: Coluna<Marcacao>[] = [
    { chave: 'nsr', titulo: 'NSR', valor: (m) => m.nsr },
    {
      chave: 'dataHora',
      titulo: 'Data e hora',
      valor: (m) => this.datas.transform(m.dataHora, 'dd/MM/yyyy HH:mm'),
    },
    { chave: 'origem', titulo: 'Origem', valor: (m) => m.origem },
    { chave: 'status', titulo: 'Status', valor: (m) => m.status },
    {
      chave: 'justificativa',
      titulo: 'Justificativa',
      valor: (m) => m.motivoDesconsideracao ?? m.justificativa,
    },
  ];
  protected readonly acoes: AcaoLinha<Marcacao>[] = [
    {
      icone: 'block',
      rotulo: 'Desconsiderar',
      visivel: (m) => m.status === 'VALIDA',
      executar: (m) => this.desconsiderar(m),
    },
  ];

  protected registrar(): void {
    const vinculoId = this.filtro().vinculoId;
    this.dialogo
      .open<DialogoMarcacao, unknown, DadosMarcacao>(DialogoMarcacao, { width: '520px' })
      .afterClosed()
      .subscribe((dados) => {
        if (!dados) {
          return;
        }
        this.api.cadastrar({ vinculoId, ...dados }).subscribe({
          next: (marcacao) => {
            this.notificacao.sucesso(`Marcação registrada com NSR ${marcacao.nsr}`);
            this.tabela()?.carregar();
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }

  private desconsiderar(marcacao: Marcacao): void {
    this.dialogo
      .open<DialogoJustificativa, DadosJustificativa, string>(DialogoJustificativa, {
        width: '480px',
        data: {
          titulo: 'Desconsiderar marcação',
          mensagem: `A batida NSR ${marcacao.nsr} deixa de contar na apuração, mas continua registrada.`,
          confirmar: 'Desconsiderar',
        },
      })
      .afterClosed()
      .subscribe((justificativa) => {
        if (!justificativa) {
          return;
        }
        this.api.desconsiderar(marcacao.id, justificativa).subscribe({
          next: () => {
            this.notificacao.sucesso('Marcação desconsiderada');
            this.tabela()?.carregar();
          },
          error: (erro) => this.notificacao.erro(erro),
        });
      });
  }
}
