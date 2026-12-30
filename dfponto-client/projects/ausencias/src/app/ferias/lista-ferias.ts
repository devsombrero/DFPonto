import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import {
  AcaoLinha,
  CabecalhoPagina,
  Coluna,
  dataLocal,
  Notificacao,
  TabelaRecurso,
} from '@dfponto/shared';
import { FeriasApi, OpcoesVinculo } from '../api';
import { Cancelamento } from '../cancelamento';
import { Ferias } from '../modelos';

@Component({
  selector: 'dfp-lista-ferias',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina titulo="Férias" descricao="Férias programadas por período aquisitivo.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Programar férias</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso
      [fonte]="api"
      [colunas]="colunas()"
      [acoes]="acoes"
      [excluivel]="false"
      nomeItem="férias"
    />
  `,
})
export class ListaFerias implements OnInit {
  protected readonly api = inject(FeriasApi);
  private readonly opcoesVinculo = inject(OpcoesVinculo);
  private readonly cancelamento = inject(Cancelamento);
  private readonly notificacao = inject(Notificacao);
  private readonly datas = inject(DatePipe);
  private readonly tabela = viewChild(TabelaRecurso<Ferias>);
  private readonly vinculos = signal(new Map<string, string>());

  protected readonly colunas = computed<Coluna<Ferias>[]>(() => {
    const vinculos = this.vinculos();
    const data = (valor?: string) => this.datas.transform(dataLocal(valor), 'dd/MM/yyyy');
    return [
      {
        chave: 'vinculo',
        titulo: 'Vínculo',
        valor: (a) => vinculos.get(a.vinculoId) ?? a.vinculoId,
      },
      {
        chave: 'aquisitivo',
        titulo: 'Período aquisitivo',
        valor: (f) => `${data(f.periodoAquisitivoInicio)} a ${data(f.periodoAquisitivoFim)}`,
      },
      { chave: 'inicio', titulo: 'Início', valor: (f) => data(f.dataInicio) },
      { chave: 'fim', titulo: 'Fim', valor: (f) => data(f.dataFim) },
      { chave: 'dias', titulo: 'Dias', valor: (f) => f.dias },
      { chave: 'abono', titulo: 'Abono', valor: (f) => f.diasAbono || '' },
      { chave: 'status', titulo: 'Status', valor: (a) => a.status },
    ];
  });
  protected readonly acoes: AcaoLinha<Ferias>[] = [
    {
      icone: 'cancel',
      rotulo: 'Cancelar',
      visivel: (a) => a.status === 'PROGRAMADA',
      executar: (a) => this.cancelar(a),
    },
  ];

  ngOnInit(): void {
    this.opcoesVinculo.carregar().subscribe({
      next: (opcoes) => this.vinculos.set(new Map(opcoes.map((o) => [o.id, o.rotulo]))),
      error: (erro) => this.notificacao.erro(erro),
    });
  }

  private cancelar(ferias: Ferias): void {
    this.cancelamento
      .cancelar(
        'Cancelar férias',
        'Os dias voltam a ser apurados normalmente e o saldo do período aquisitivo é devolvido.',
        (motivo) => this.api.cancelar(ferias.id, motivo),
      )
      .subscribe(() => {
        this.notificacao.sucesso('Férias canceladas');
        this.tabela()?.carregar();
      });
  }
}
