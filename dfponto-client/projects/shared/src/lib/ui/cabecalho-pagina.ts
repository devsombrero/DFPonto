import { Component, input } from '@angular/core';

@Component({
  selector: 'dfp-cabecalho-pagina',
  template: `
    <header class="dfp-cabecalho">
      <div>
        <h1>{{ titulo() }}</h1>
        @if (descricao()) {
          <p>{{ descricao() }}</p>
        }
      </div>
      <div class="dfp-cabecalho__acoes"><ng-content /></div>
    </header>
  `,
  styles: `
    .dfp-cabecalho {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      margin-bottom: 24px;
    }
    h1 {
      font: var(--mat-sys-headline-small);
      margin: 0;
    }
    p {
      margin: 4px 0 0;
      color: var(--mat-sys-on-surface-variant);
    }
    .dfp-cabecalho__acoes {
      display: flex;
      gap: 8px;
    }
  `,
})
export class CabecalhoPagina {
  readonly titulo = input.required<string>();
  readonly descricao = input<string>();
}
