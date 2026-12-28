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
import { AfastamentoApi, OpcoesVinculo } from '../api';
import { Cancelamento } from '../cancelamento';
import { Afastamento, TIPOS_AFASTAMENTO } from '../modelos';

@Component({
  selector: 'dfp-lista-afastamentos',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  providers: [DatePipe],
  template: `
    <dfp-cabecalho-pagina titulo="Afastamentos" descricao="Licenças e atestados dos vínculos.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Novo afastamento</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso
      [fonte]="api"
      [colunas]="colunas()"
      [acoes]="acoes"
      [excluivel]="false"
      nomeItem="afastamento"
    />
  `,
})
export class ListaAfastamentos implements OnInit {
  protected readonly api = inject(AfastamentoApi);
  private readonly opcoesVinculo = inject(OpcoesVinculo);
  private readonly cancelamento = inject(Cancelamento);
  private readonly notificacao = inject(Notificacao);
  private readonly datas = inject(DatePipe);
  private readonly tabela = viewChild(TabelaRecurso<Afastamento>);
  private readonly vinculos = signal(new Map<string, string>());

  protected readonly colunas = computed<Coluna<Afastamento>[]>(() => {
    const vinculos = this.vinculos();
    const data = (valor?: string) => this.datas.transform(dataLocal(valor), 'dd/MM/yyyy');
    return [
      {
        chave: 'vinculo',
        titulo: 'Vínculo',
        valor: (a) => vinculos.get(a.vinculoId) ?? a.vinculoId,
      },
      { chave: 'tipo', titulo: 'Tipo', valor: (a) => TIPOS_AFASTAMENTO[a.tipo]?.rotulo ?? a.tipo },
      { chave: 'inicio', titulo: 'Início', valor: (a) => data(a.dataInicio) },
      { chave: 'fim', titulo: 'Fim', valor: (a) => data(a.dataFim) ?? 'Sem previsão' },
      { chave: 'cid', titulo: 'CID', valor: (a) => a.cid },
      { chave: 'status', titulo: 'Status', valor: (a) => a.status },
    ];
  });
  protected readonly acoes: AcaoLinha<Afastamento>[] = [
    {
      icone: 'cancel',
      rotulo: 'Cancelar',
      visivel: (a) => a.status === 'ATIVO',
      executar: (a) => this.cancelar(a),
    },
  ];

  ngOnInit(): void {
    this.opcoesVinculo.carregar().subscribe({
      next: (opcoes) => this.vinculos.set(new Map(opcoes.map((o) => [o.id, o.rotulo]))),
      error: (erro) => this.notificacao.erro(erro),
    });
  }

  private cancelar(afastamento: Afastamento): void {
    this.cancelamento
      .cancelar(
        'Cancelar afastamento',
        'Os dias voltam a ser apurados normalmente. O registro continua na lista.',
        (motivo) => this.api.cancelar(afastamento.id, motivo),
      )
      .subscribe(() => {
        this.notificacao.sucesso('Afastamento cancelado');
        this.tabela()?.carregar();
      });
  }
}
