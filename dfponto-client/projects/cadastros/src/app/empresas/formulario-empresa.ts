import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { EmpresaApi } from '../api';
import { Empresa } from '../modelos';

@Component({
  selector: 'dfp-formulario-empresa',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    CabecalhoPagina,
  ],
  templateUrl: './formulario-empresa.html',
  styleUrl: '../formulario.scss',
})
export class FormularioEmpresa implements OnInit {
  private readonly api = inject(EmpresaApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly salvando = signal(false);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    razaoSocial: ['', Validators.required],
    nomeFantasia: [''],
    cnpj: ['', [Validators.required, Validators.pattern(/^\d{14}$/)]],
    inscricaoEstadual: [''],
    email: ['', [Validators.required, Validators.email]],
    telefone: ['', Validators.required],
    status: ['ATIVA'],
    endereco: inject(FormBuilder).nonNullable.group({
      cep: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
      logradouro: ['', Validators.required],
      numero: ['', Validators.required],
      complemento: [''],
      bairro: ['', Validators.required],
      cidade: ['', Validators.required],
      uf: ['', [Validators.required, Validators.pattern(/^[A-Z]{2}$/)]],
    }),
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.buscar(id).subscribe({
        next: (empresa) => this.form.patchValue(empresa),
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
    const corpo = semVazios(this.form.getRawValue()) as Partial<Empresa>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Empresa atualizada' : 'Empresa cadastrada');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
