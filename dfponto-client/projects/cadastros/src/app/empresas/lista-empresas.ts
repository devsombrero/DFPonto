import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CabecalhoPagina, Coluna, TabelaRecurso } from '@dfponto/shared';
import { EmpresaApi } from '../api';
import { Empresa } from '../modelos';

@Component({
  selector: 'dfp-lista-empresas',
  imports: [RouterLink, MatButtonModule, MatIconModule, CabecalhoPagina, TabelaRecurso],
  template: `
    <dfp-cabecalho-pagina titulo="Empresas" descricao="Empregadores cadastrados.">
      <a mat-flat-button routerLink="novo"><mat-icon>add</mat-icon> Nova empresa</a>
    </dfp-cabecalho-pagina>
    <dfp-tabela-recurso [fonte]="api" [colunas]="colunas" nomeItem="empresa" />
  `,
})
export class ListaEmpresas {
  protected readonly api = inject(EmpresaApi);
  protected readonly colunas: Coluna<Empresa>[] = [
    { chave: 'razaoSocial', titulo: 'Razão social', valor: (e) => e.razaoSocial },
    { chave: 'cnpj', titulo: 'CNPJ', valor: (e) => formatarCnpj(e.cnpj) },
    {
      chave: 'cidade',
      titulo: 'Cidade',
      valor: (e) => e.endereco && `${e.endereco.cidade}/${e.endereco.uf}`,
    },
    { chave: 'status', titulo: 'Status', valor: (e) => e.status },
  ];
}

export function formatarCnpj(cnpj: string | undefined): string | undefined {
  return cnpj?.replace(/^(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})$/, '$1.$2.$3/$4-$5');
}
