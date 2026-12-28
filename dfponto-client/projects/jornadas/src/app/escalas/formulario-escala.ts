import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, dataIso, dataLocal, Notificacao, semVazios } from '@dfponto/shared';
import { forkJoin } from 'rxjs';
import { EscalaApi, JornadaApi, VinculoApi } from '../api';
import { Escala, horas } from '../modelos';

interface Opcao {
  id: string;
  rotulo: string;
}

@Component({
  selector: 'dfp-formulario-escala',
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
  template: `
    <dfp-cabecalho-pagina
      [titulo]="id() ? 'Editar escala' : 'Nova escala'"
      descricao="A apuração diária recalcula todos os dias desde a data de início."
    />
    <form [formGroup]="form" (ngSubmit)="salvar()">
      <div class="campos">
        <mat-form-field>
          <mat-label>Vínculo</mat-label>
          <mat-select formControlName="vinculoId" required>
            @for (opcao of vinculos(); track opcao.id) {
              <mat-option [value]="opcao.id">{{ opcao.rotulo }}</mat-option>
            }
          </mat-select>
          <mat-error>Escolha o vínculo</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Jornada</mat-label>
          <mat-select formControlName="jornadaId" required>
            @for (opcao of jornadas(); track opcao.id) {
              <mat-option [value]="opcao.id">{{ opcao.rotulo }}</mat-option>
            }
          </mat-select>
          <mat-error>Escolha a jornada</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Início</mat-label>
          <input matInput [matDatepicker]="inicio" formControlName="dataInicio" required />
          <mat-datepicker-toggle matIconSuffix [for]="inicio" />
          <mat-datepicker #inicio />
          <mat-error>Informe a data de início</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>Fim</mat-label>
          <input
            matInput
            [matDatepicker]="fim"
            [min]="form.controls.dataInicio.value"
            formControlName="dataFim"
          />
          <mat-datepicker-toggle matIconSuffix [for]="fim" />
          <mat-datepicker #fim />
          <mat-hint>Em branco: sem data de fim</mat-hint>
          <mat-error>O fim não pode ser antes do início</mat-error>
        </mat-form-field>
      </div>
      <div class="botoes">
        <a mat-button routerLink="..">Cancelar</a>
        <button mat-flat-button type="submit" [disabled]="salvando() || form.controls.jornadaId.disabled">Salvar</button>
      </div>
    </form>
  `,
  styleUrl: '../formulario.scss',
})
export class FormularioEscala implements OnInit {
  private readonly api = inject(EscalaApi);
  private readonly vinculoApi = inject(VinculoApi);
  private readonly jornadaApi = inject(JornadaApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly salvando = signal(false);
  protected readonly vinculos = signal<Opcao[]>([]);
  protected readonly jornadas = signal<Opcao[]>([]);
  protected readonly form = inject(FormBuilder).group({
    vinculoId: ['', Validators.required],
    jornadaId: ['', Validators.required],
    dataInicio: [null as Date | null, Validators.required],
    dataFim: [null as Date | null],
  });

  ngOnInit(): void {
    const id = this.id();
    forkJoin([this.vinculoApi.listar(0, 100), this.jornadaApi.listar(0, 100)]).subscribe({
      next: ([vinculos, jornadas]) => {
        this.vinculos.set(
          vinculos.conteudo
            // Na edição o vínculo não muda, então vínculos inativos só aparecem para exibição.
            .filter((v) => id || v.status === 'ATIVO')
            .map((v) => ({ id: v.id, rotulo: `Matrícula ${v.matricula}` })),
        );
        this.jornadas.set(
          jornadas.conteudo.map((j) => ({
            id: j.id,
            rotulo: `${j.descricao} (${horas(j.cargaSemanalMinutos) ?? '-'})`,
          })),
        );
      },
      error: (erro) => this.notificacao.erro(erro),
    });
    if (id) {
      this.form.disable();
      this.api.buscar(id).subscribe({
        next: (escala) => this.preencher(escala),
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  private preencher(escala: Escala): void {
    this.form.patchValue({
      vinculoId: escala.vinculoId,
      jornadaId: escala.jornadaId,
      dataInicio: dataLocal(escala.dataInicio),
      dataFim: dataLocal(escala.dataFim),
    });
    this.form.enable();
    // O msEscalaTrabalhador não troca o vínculo de uma escala existente.
    this.form.controls.vinculoId.disable();
  }

  protected salvar(): void {
    if (this.form.controls.jornadaId.disabled) {
      return;
    }
    const { dataInicio, dataFim } = this.form.controls;
    if (dataInicio.value && dataFim.value && dataFim.value < dataInicio.value) {
      dataFim.setErrors({ min: true });
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const id = this.id();
    const valor = this.form.getRawValue();
    const corpo = semVazios({
      vinculoId: id ? undefined : valor.vinculoId,
      jornadaId: valor.jornadaId,
      dataInicio: dataIso(valor.dataInicio),
      dataFim: dataIso(valor.dataFim),
    }) as Partial<Escala>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Escala atualizada' : 'Escala cadastrada');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
