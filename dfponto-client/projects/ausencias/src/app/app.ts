import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';

/** Casca mínima para rodar o MFE sozinho na porta 4204; no shell só as rotas são usadas. */
@Component({
  selector: 'dfp-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatButtonModule, MatToolbarModule],
  template: `
    <mat-toolbar>
      <span class="titulo">DFPonto · Ausências</span>
      @for (link of links; track link.rota) {
        <a mat-button [routerLink]="link.rota" routerLinkActive="ativo">{{ link.rotulo }}</a>
      }
    </mat-toolbar>
    <main><router-outlet /></main>
  `,
  styles: `
    .titulo {
      margin-right: 16px;
    }
    .ativo {
      background: var(--mat-sys-secondary-container);
    }
    main {
      padding: 24px;
      max-width: 1280px;
      margin: 0 auto;
    }
  `,
})
export class App {
  protected readonly links = [
    { rota: '/afastamentos', rotulo: 'Afastamentos' },
    { rota: '/ferias', rotulo: 'Férias' },
  ];
}
