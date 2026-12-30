import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { ColaboradorApi } from '../api';
import { Colaborador, Status } from '../modelos';
import { CamposContato, CamposDocumentos, CamposEndereco } from './campos';
import { corpoDadosPessoais, gruposColaborador, preencherColaborador } from './campos-colaborador';
import { CamposPessoais } from './campos-pessoais';

@Component({
  selector: 'dfp-edicao-colaborador',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule,
    CabecalhoPagina,
    CamposPessoais,
    CamposContato,
    CamposEndereco,
    CamposDocumentos,
  ],
  templateUrl: './edicao-colaborador.html',
  styleUrl: '../formulario.scss',
})
export class EdicaoColaborador implements OnInit {
  private readonly api = inject(ColaboradorApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  readonly id = input.required<string>();
  protected readonly salvando = signal(false);
  protected readonly grupos = gruposColaborador(this.fb);
  protected readonly status = this.fb.nonNullable.control<Status>('ATIVO');
  protected readonly form = this.fb.group({ ...this.grupos, status: this.status });

  ngOnInit(): void {
    this.api.buscar(this.id()).subscribe({
      next: (colaborador) => {
        preencherColaborador(this.grupos, colaborador);
        this.status.setValue(colaborador.status ?? 'ATIVO');
      },
      error: (erro) => this.notificacao.erro(erro),
    });
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const corpo = semVazios({
      ...corpoDadosPessoais(this.grupos.dadosPessoais.getRawValue()),
      contatos: this.grupos.contatos.getRawValue(),
      endereco: this.grupos.endereco.getRawValue(),
      documentos: this.grupos.documentos.getRawValue(),
      status: this.status.value,
    }) as Partial<Colaborador>;
    this.salvando.set(true);
    this.api.atualizar(this.id(), corpo).subscribe({
      next: () => {
        this.notificacao.sucesso('Colaborador atualizado');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
