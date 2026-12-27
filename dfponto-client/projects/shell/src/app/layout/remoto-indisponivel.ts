import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'dfp-remoto-indisponivel',
  imports: [MatIconModule],
  template: `
    <section class="aviso">
      <mat-icon>cloud_off</mat-icon>
      <h1>Módulo indisponível</h1>
      <p>
        O microfrontend <strong>{{ remoto }}</strong> não respondeu. Suba o MFE e recarregue a
        página.
      </p>
    </section>
  `,
  styles: `
    .aviso {
      max-width: 520px;
      margin: 64px auto;
      text-align: center;
      color: var(--mat-sys-on-surface-variant);
    }
    mat-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
    }
  `,
})
export class RemotoIndisponivel {
  protected readonly remoto = inject(ActivatedRoute).snapshot.data['remoto'] as string;
}
