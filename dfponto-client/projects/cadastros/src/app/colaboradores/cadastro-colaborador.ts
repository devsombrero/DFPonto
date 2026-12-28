import { Component, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatStepper, MatStepperModule } from '@angular/material/stepper';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { map, Observable, of, switchMap } from 'rxjs';
import { ColaboradorApi, EtapaColaborador } from '../api';
import { CamposContato, CamposDocumentos, CamposEndereco } from './campos';
import { corpoDadosPessoais, gruposColaborador } from './campos-colaborador';
import { CamposPessoais } from './campos-pessoais';

/** Cadastro em etapas do msTrabalhador: cada passo grava no rascunho antes de seguir. */
@Component({
  selector: 'dfp-cadastro-colaborador',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatStepperModule,
    CabecalhoPagina,
    CamposPessoais,
    CamposContato,
    CamposEndereco,
    CamposDocumentos,
  ],
  templateUrl: './cadastro-colaborador.html',
  styleUrl: '../formulario.scss',
})
export class CadastroColaborador {
  private readonly api = inject(ColaboradorApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly stepper = viewChild.required(MatStepper);

  protected readonly enviando = signal(false);
  protected readonly cadastroId = signal<string | null>(null);
  protected readonly grupos = gruposColaborador(this.fb);
  protected readonly finalizacao = this.fb.nonNullable.group({ urlFoto: [''] });

  constructor() {
    // Uma etapa alterada depois de gravada precisa ser gravada de novo antes de seguir.
    const etapas: FormGroup[] = [
      this.grupos.contatos,
      this.grupos.endereco,
      this.grupos.documentos,
    ];
    etapas.forEach((grupo, i) =>
      grupo.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => {
        const passo = this.stepper().steps.get(i + 1);
        if (passo) {
          passo.completed = false;
        }
      }),
    );
  }

  protected enviarDadosPessoais(): void {
    const grupo = this.grupos.dadosPessoais;
    this.enviar('dados-pessoais', grupo, () => corpoDadosPessoais(grupo.getRawValue()));
  }

  protected enviarContatos(): void {
    this.enviar('contatos', this.grupos.contatos, () => ({
      contatos: this.grupos.contatos.getRawValue(),
    }));
  }

  protected enviarEndereco(): void {
    this.enviar('enderecos', this.grupos.endereco, () => ({
      endereco: this.grupos.endereco.getRawValue(),
    }));
  }

  protected enviarDocumentos(): void {
    this.enviar('documentos', this.grupos.documentos, () => ({
      documentos: this.grupos.documentos.getRawValue(),
    }));
  }

  protected finalizar(): void {
    this.enviar('finalizacao', this.finalizacao, () => this.finalizacao.getRawValue(), true);
  }

  private enviar(
    etapa: EtapaColaborador,
    grupo: FormGroup,
    corpo: () => object,
    ultima = false,
  ): void {
    if (grupo.invalid) {
      grupo.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    const atual = this.cadastroId();
    const cadastroId$: Observable<string> = atual
      ? of(atual)
      : this.api.iniciarCadastro().pipe(map((retorno) => retorno.cadastroId));
    cadastroId$
      .pipe(
        switchMap((cadastroId) => {
          this.cadastroId.set(cadastroId);
          // Seções vazias viram objetos vazios: o msTrabalhador exige a seção em cada etapa.
          return this.api.registrarEtapa(etapa, { ...corpoEtapa(corpo()), cadastroId });
        }),
      )
      .subscribe({
        next: () => {
          this.enviando.set(false);
          if (ultima) {
            this.notificacao.sucesso('Colaborador cadastrado');
            this.router.navigate(['..'], { relativeTo: this.rota });
          } else {
            // A etapa só conta como concluída depois de gravada: o cabeçalho não pula etapas.
            const passo = this.stepper().selected;
            if (passo) {
              passo.completed = true;
            }
            this.stepper().next();
          }
        },
        error: (erro) => {
          this.enviando.set(false);
          this.notificacao.erro(erro);
        },
      });
  }
}

function corpoEtapa(corpo: object): object {
  const limpo = semVazios(corpo) ?? {};
  for (const secao of ['contatos', 'endereco', 'documentos']) {
    if (secao in corpo && !(secao in limpo)) {
      (limpo as Record<string, object>)[secao] = {};
    }
  }
  return limpo;
}
