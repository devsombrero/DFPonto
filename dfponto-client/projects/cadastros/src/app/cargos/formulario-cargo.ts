import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { CargoApi } from '../api';
import { Cargo } from '../modelos';

@Component({
  selector: 'dfp-formulario-cargo',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    CabecalhoPagina,
  ],
  template: `
    <dfp-cabecalho-pagina [titulo]="id() ? 'Editar cargo' : 'Novo cargo'" />
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <div class="campos">
        <mat-form-field>
          <mat-label>Nome</mat-label>
          <input matInput formControlName="nome" required />
          <mat-error>Informe o nome</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>CBO</mat-label>
          <input matInput formControlName="cbo" inputmode="numeric" maxlength="6" required />
          <mat-error>CBO deve ter 6 dígitos</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Nível</mat-label>
          <input matInput formControlName="nivel" />
        </mat-form-field>
        @if (id()) {
          <mat-form-field>
            <mat-label>Status</mat-label>
            <mat-select formControlName="status">
              <mat-option value="ATIVO">Ativo</mat-option>
              <mat-option value="INATIVO">Inativo</mat-option>
            </mat-select>
          </mat-form-field>
        }
        <mat-form-field class="largo">
          <mat-label>Descrição</mat-label>
          <textarea matInput formControlName="descricao" rows="3"></textarea>
        </mat-form-field>
      </div>
      <div class="botoes">
        <a mat-button routerLink="..">Cancelar</a>
        <button mat-flat-button type="submit" [disabled]="salvando()">Salvar</button>
      </div>
    </form>
  `,
  styleUrl: '../formulario.scss',
})
export class FormularioCargo implements OnInit {
  private readonly api = inject(CargoApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly salvando = signal(false);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    nome: ['', Validators.required],
    cbo: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
    nivel: [''],
    descricao: [''],
    status: ['ATIVO'],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.buscar(id).subscribe({
        next: (cargo) => this.form.patchValue(cargo),
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const id = this.id();
    const corpo = semVazios(this.form.getRawValue()) as Partial<Cargo>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Cargo atualizado' : 'Cargo cadastrado');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
