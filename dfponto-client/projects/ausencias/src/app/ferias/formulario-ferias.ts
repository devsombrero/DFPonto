import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, dataIso, dataLocal, Notificacao, semVazios } from '@dfponto/shared';
import { FeriasApi, OpcaoVinculo, OpcoesVinculo } from '../api';
import { Ferias, FERIAS } from '../modelos';

@Component({
  selector: 'dfp-formulario-ferias',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    CabecalhoPagina,
  ],
  styleUrl: '../formulario.scss',
  template: `
    <dfp-cabecalho-pagina
      [titulo]="id() ? 'Editar férias' : 'Programar férias'"
      [descricao]="
        cancelada()
          ? 'Férias canceladas: ' + cancelada()
          : 'Até 3 períodos por período aquisitivo, somando no máximo 30 dias com o abono, e um deles com pelo menos 14 dias.'
      "
    />
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <div class="campos">
        <mat-form-field class="largo">
          <mat-label>Vínculo</mat-label>
          <mat-select formControlName="vinculoId" required>
            @for (opcao of vinculos(); track opcao.id) {
              <mat-option [value]="opcao.id">{{ opcao.rotulo }}</mat-option>
            }
          </mat-select>
          <mat-error>Escolha o vínculo</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Início do período aquisitivo</mat-label>
          <input
            matInput
            [matDatepicker]="aquisitivo"
            formControlName="periodoAquisitivoInicio"
            required
          />
          <mat-datepicker-toggle matIconSuffix [for]="aquisitivo" />
          <mat-datepicker #aquisitivo />
          <mat-hint>Os 12 meses precisam estar completos</mat-hint>
          <mat-error>Informe o início do período aquisitivo</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Início das férias</mat-label>
          <input matInput [matDatepicker]="inicio" formControlName="dataInicio" required />
          <mat-datepicker-toggle matIconSuffix [for]="inicio" />
          <mat-datepicker #inicio />
          <mat-error>Informe a data de início</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Dias</mat-label>
          <input matInput type="number" formControlName="dias" required />
          <mat-error>De {{ regras.diasMinimos }} a {{ regras.diasDireito }} dias</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Dias de abono</mat-label>
          <input matInput type="number" formControlName="diasAbono" />
          <mat-hint>Venda de até {{ regras.abonoMaximo }} dias</mat-hint>
          <mat-error>{{ erroAbono() }}</mat-error>
        </mat-form-field>
        <mat-form-field class="largo">
          <mat-label>Observação</mat-label>
          <textarea matInput formControlName="observacao" rows="2" maxlength="500"></textarea>
        </mat-form-field>
      </div>
      <div class="botoes">
        <a mat-button routerLink="..">Voltar</a>
        <button mat-flat-button type="submit" [disabled]="salvando() || form.disabled">
          Salvar
        </button>
      </div>
    </form>
  `,
})
export class FormularioFerias implements OnInit {
  private readonly api = inject(FeriasApi);
  private readonly opcoesVinculo = inject(OpcoesVinculo);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly regras = FERIAS;
  protected readonly salvando = signal(false);
  protected readonly cancelada = signal<string | null>(null);
  protected readonly vinculos = signal<OpcaoVinculo[]>([]);
  protected readonly erroAbono = signal('');
  protected readonly form = inject(FormBuilder).group({
    vinculoId: ['', Validators.required],
    periodoAquisitivoInicio: [null as Date | null, Validators.required],
    dataInicio: [null as Date | null, Validators.required],
    dias: [
      null as number | null,
      [Validators.required, Validators.min(FERIAS.diasMinimos), Validators.max(FERIAS.diasDireito)],
    ],
    diasAbono: [null as number | null],
    observacao: [''],
  });

  ngOnInit(): void {
    const id = this.id();
    this.opcoesVinculo.carregar().subscribe({
      next: (vinculos) => this.vinculos.set(vinculos.filter((v) => id || v.status === 'ATIVO')),
      error: (erro) => this.notificacao.erro(erro),
    });
    if (id) {
      this.form.disable();
      this.api.buscar(id).subscribe({
        next: (ferias) => this.preencher(ferias),
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  private preencher(ferias: Ferias): void {
    this.form.patchValue({
      vinculoId: ferias.vinculoId,
      periodoAquisitivoInicio: dataLocal(ferias.periodoAquisitivoInicio),
      dataInicio: dataLocal(ferias.dataInicio),
      dias: ferias.dias,
      diasAbono: ferias.diasAbono ?? null,
      observacao: ferias.observacao ?? '',
    });
    if (ferias.status === 'CANCELADA') {
      this.cancelada.set(ferias.motivoCancelamento ?? 'sem motivo');
      return;
    }
    this.form.enable();
    // O msFerias não troca o vínculo de férias existentes.
    this.form.controls.vinculoId.disable();
  }

  private validarAbono(): void {
    const { dias, diasAbono } = this.form.getRawValue();
    let erro = '';
    if (diasAbono !== null && (diasAbono < 0 || diasAbono > FERIAS.abonoMaximo)) {
      erro = `O abono vai de 0 a ${FERIAS.abonoMaximo} dias`;
    } else if (diasAbono && dias && dias + diasAbono > FERIAS.diasDireito) {
      erro = `Dias e abono somam mais de ${FERIAS.diasDireito}`;
    }
    this.erroAbono.set(erro);
    this.form.controls.diasAbono.setErrors(erro ? { abono: true } : null);
  }

  protected salvar(): void {
    if (this.form.disabled) {
      return;
    }
    this.validarAbono();
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const id = this.id();
    const valor = this.form.getRawValue();
    const corpo = semVazios({
      vinculoId: id ? undefined : valor.vinculoId,
      periodoAquisitivoInicio: dataIso(valor.periodoAquisitivoInicio),
      dataInicio: dataIso(valor.dataInicio),
      dias: valor.dias,
      diasAbono: valor.diasAbono,
      observacao: valor.observacao,
    }) as Partial<Ferias>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Férias atualizadas' : 'Férias programadas');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
