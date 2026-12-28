import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { DepartamentoApi } from '../api';
import { Departamento } from '../modelos';

@Component({
  selector: 'dfp-formulario-departamento',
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
    <dfp-cabecalho-pagina [titulo]="id() ? 'Editar departamento' : 'Novo departamento'" />
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <div class="campos">
        <mat-form-field>
          <mat-label>Nome</mat-label>
          <input matInput formControlName="nome" required />
          <mat-error>Informe o nome</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Código</mat-label>
          <input matInput formControlName="codigo" maxlength="10" required />
          <mat-hint>Até 10 letras maiúsculas ou dígitos</mat-hint>
          <mat-error>Até 10 letras maiúsculas ou dígitos</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Centro de custo</mat-label>
          <input matInput formControlName="centroCusto" />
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
export class FormularioDepartamento implements OnInit {
  private readonly api = inject(DepartamentoApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly salvando = signal(false);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    nome: ['', Validators.required],
    codigo: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{1,10}$/)]],
    centroCusto: [''],
    descricao: [''],
    status: ['ATIVO'],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.buscar(id).subscribe({
        next: (departamento) => this.form.patchValue(departamento),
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
    const corpo = semVazios(this.form.getRawValue()) as Partial<Departamento>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Departamento atualizado' : 'Departamento cadastrado');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
