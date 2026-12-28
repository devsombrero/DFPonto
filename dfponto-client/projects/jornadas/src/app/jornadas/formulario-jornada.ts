import { Component, inject, input, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CabecalhoPagina, Notificacao, semVazios } from '@dfponto/shared';
import { JornadaApi } from '../api';
import { DIAS, DiaJornada, horas, Jornada } from '../modelos';

/** Dia de trabalho precisa de entrada e saída; o intervalo, se houver, precisa das duas pontas. */
export function validarDia(controle: AbstractControl): ValidationErrors | null {
  const dia = controle.value as DiaJornada;
  if (dia.folga) {
    return null;
  }
  if (!dia.entrada || !dia.saida) {
    return { horario: true };
  }
  if (!dia.saidaIntervalo !== !dia.retornoIntervalo) {
    return { intervalo: true };
  }
  return null;
}

@Component({
  selector: 'dfp-formulario-jornada',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatInputModule,
    CabecalhoPagina,
  ],
  template: `
    <dfp-cabecalho-pagina
      [titulo]="id() ? 'Editar jornada' : 'Nova jornada'"
      descricao="A API recusa jornadas sem folga, acima de 8h no dia ou 44h na semana, ou com intervalo fora da CLT."
    />
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <div class="campos">
        <mat-form-field class="largo">
          <mat-label>Descrição</mat-label>
          <input matInput formControlName="descricao" maxlength="100" required />
          <mat-error>Informe a descrição</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Tolerância (minutos)</mat-label>
          <input matInput type="number" formControlName="toleranciaMinutos" min="0" max="10" />
          <mat-error>De 0 a 10 minutos</mat-error>
        </mat-form-field>
        @if (cargaSemanal()) {
          <p>Carga semanal atual: {{ cargaSemanal() }}</p>
        }
      </div>

      <fieldset formArrayName="dias">
        <legend>Semana</legend>
        @for (dia of form.controls.dias.controls; track $index) {
          <div class="dia" [formGroupName]="$index">
            <strong>{{ dias[$index].rotulo }}</strong>
            <mat-checkbox formControlName="folga">Folga</mat-checkbox>
            @if (!dia.value.folga) {
              <mat-form-field>
                <mat-label>Entrada</mat-label>
                <input matInput type="time" formControlName="entrada" />
              </mat-form-field>
              <mat-form-field>
                <mat-label>Saída intervalo</mat-label>
                <input matInput type="time" formControlName="saidaIntervalo" />
              </mat-form-field>
              <mat-form-field>
                <mat-label>Retorno intervalo</mat-label>
                <input matInput type="time" formControlName="retornoIntervalo" />
              </mat-form-field>
              <mat-form-field>
                <mat-label>Saída</mat-label>
                <input matInput type="time" formControlName="saida" />
              </mat-form-field>
              @if (dia.touched && dia.hasError('horario')) {
                <span class="erro">Informe entrada e saída</span>
              } @else if (dia.touched && dia.hasError('intervalo')) {
                <span class="erro">Informe a saída e o retorno do intervalo</span>
              }
            }
          </div>
        }
      </fieldset>

      <div class="botoes">
        <a mat-button routerLink="..">Cancelar</a>
        <button mat-flat-button type="submit" [disabled]="salvando() || form.disabled">
          Salvar
        </button>
      </div>
    </form>
  `,
  styleUrl: '../formulario.scss',
  styles: `
    .dia {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 0 12px;
    }
    .dia strong {
      width: 72px;
    }
    .erro {
      color: var(--mat-sys-error);
    }
  `,
})
export class FormularioJornada implements OnInit {
  private readonly api = inject(JornadaApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder).nonNullable;

  readonly id = input<string>();
  protected readonly dias = DIAS;
  protected readonly salvando = signal(false);
  protected readonly cargaSemanal = signal<string | undefined>(undefined);
  protected readonly form = this.fb.group({
    descricao: ['', Validators.required],
    toleranciaMinutos: [5, [Validators.required, Validators.min(0), Validators.max(10)]],
    dias: this.fb.array(
      DIAS.map(({ dia }) => {
        const fimDeSemana = dia === 'SATURDAY' || dia === 'SUNDAY';
        return this.fb.group(
          {
            diaSemana: [dia],
            folga: [fimDeSemana],
            entrada: [fimDeSemana ? '' : '08:00'],
            saidaIntervalo: [fimDeSemana ? '' : '12:00'],
            retornoIntervalo: [fimDeSemana ? '' : '13:00'],
            saida: [fimDeSemana ? '' : '17:00'],
          },
          { validators: validarDia },
        );
      }),
    ),
  });

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      // Sem isso, salvar antes de carregar mandaria a semana padrão no lugar da gravada.
      this.form.disable();
      this.api.buscar(id).subscribe({
        next: (jornada) => {
          this.preencher(jornada);
          this.form.enable();
        },
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  private preencher(jornada: Jornada): void {
    this.form.patchValue({
      descricao: jornada.descricao,
      toleranciaMinutos: jornada.toleranciaMinutos,
      dias: DIAS.map(({ dia }) => {
        const atual = jornada.dias.find((d) => d.diaSemana === dia);
        return {
          diaSemana: dia,
          folga: atual?.folga ?? true,
          entrada: atual?.entrada ?? '',
          saidaIntervalo: atual?.saidaIntervalo ?? '',
          retornoIntervalo: atual?.retornoIntervalo ?? '',
          saida: atual?.saida ?? '',
        };
      }),
    });
    this.cargaSemanal.set(horas(jornada.cargaSemanalMinutos));
  }

  protected salvar(): void {
    if (this.form.disabled) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const valor = this.form.getRawValue();
    const corpo = semVazios({
      ...valor,
      dias: valor.dias.map((d) => (d.folga ? { diaSemana: d.diaSemana, folga: true } : d)),
    }) as Partial<Jornada>;
    const id = this.id();
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Jornada atualizada' : 'Jornada cadastrada');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
