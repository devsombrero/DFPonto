import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, dataIso, dataLocal, Notificacao, semVazios } from '@dfponto/shared';
import { AfastamentoApi, OpcaoVinculo, OpcoesVinculo } from '../api';
import { Afastamento, diasEntre, TipoAfastamento, TIPOS_AFASTAMENTO } from '../modelos';

@Component({
  selector: 'dfp-formulario-afastamento',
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
      [titulo]="id() ? 'Editar afastamento' : 'Novo afastamento'"
      [descricao]="
        cancelado()
          ? 'Afastamento cancelado: ' + cancelado()
          : 'Os dias afastados ficam zerados na apuração diária.'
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
          <mat-label>Tipo</mat-label>
          <mat-select formControlName="tipo" required>
            @for (tipo of tipos; track tipo[0]) {
              <mat-option [value]="tipo[0]">{{ tipo[1].rotulo }}</mat-option>
            }
          </mat-select>
          @if (regra(); as regra) {
            @if (regra.maximoDias) {
              <mat-hint>Até {{ regra.maximoDias }} dia(s)</mat-hint>
            }
          }
          <mat-error>Escolha o tipo</mat-error>
        </mat-form-field>
        <mat-form-field>
          <mat-label>CID</mat-label>
          <input matInput formControlName="cid" placeholder="J11 ou J11.1" />
          <mat-error>Use o formato J11 ou J11.1</mat-error>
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
          @if (!regra()?.exigeFim) {
            <mat-hint>Em branco: sem previsão de retorno</mat-hint>
          }
          <mat-error>{{ erroFim() }}</mat-error>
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
export class FormularioAfastamento implements OnInit {
  private readonly api = inject(AfastamentoApi);
  private readonly opcoesVinculo = inject(OpcoesVinculo);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly tipos = Object.entries(TIPOS_AFASTAMENTO) as [
    TipoAfastamento,
    (typeof TIPOS_AFASTAMENTO)[TipoAfastamento],
  ][];
  protected readonly salvando = signal(false);
  protected readonly cancelado = signal<string | null>(null);
  protected readonly vinculos = signal<OpcaoVinculo[]>([]);
  protected readonly regra = signal<(typeof TIPOS_AFASTAMENTO)[TipoAfastamento] | null>(null);
  protected readonly erroFim = signal('');
  protected readonly form = inject(FormBuilder).group({
    vinculoId: ['', Validators.required],
    tipo: [null as TipoAfastamento | null, Validators.required],
    cid: ['', Validators.pattern(/^[A-Z][0-9]{2}(\.[0-9])?$/)],
    dataInicio: [null as Date | null, Validators.required],
    dataFim: [null as Date | null],
    observacao: [''],
  });

  constructor() {
    this.form.controls.tipo.valueChanges.subscribe((tipo) =>
      this.regra.set(tipo ? TIPOS_AFASTAMENTO[tipo] : null),
    );
  }

  ngOnInit(): void {
    const id = this.id();
    this.opcoesVinculo.carregar().subscribe({
      next: (vinculos) => this.vinculos.set(vinculos.filter((v) => id || v.status === 'ATIVO')),
      error: (erro) => this.notificacao.erro(erro),
    });
    if (id) {
      this.form.disable();
      this.api.buscar(id).subscribe({
        next: (afastamento) => this.preencher(afastamento),
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  private preencher(afastamento: Afastamento): void {
    this.form.patchValue({
      vinculoId: afastamento.vinculoId,
      tipo: afastamento.tipo,
      cid: afastamento.cid ?? '',
      dataInicio: dataLocal(afastamento.dataInicio),
      dataFim: dataLocal(afastamento.dataFim),
      observacao: afastamento.observacao ?? '',
    });
    if (afastamento.status === 'CANCELADO') {
      this.cancelado.set(afastamento.motivoCancelamento ?? 'sem motivo');
      return;
    }
    this.form.enable();
    // O msAfastamento não troca o vínculo de um afastamento existente.
    this.form.controls.vinculoId.disable();
  }

  /** Mesmas regras do msAfastamento, para avisar antes de enviar. */
  private validarFim(): void {
    const { dataInicio, dataFim } = this.form.getRawValue();
    const controle = this.form.controls.dataFim;
    const regra = this.regra();
    let erro = '';
    if (controle.hasError('matDatepickerParse')) {
      erro = 'Data inválida';
    } else if (!dataFim) {
      erro = regra?.exigeFim ? 'Informe a data de fim para este tipo' : '';
    } else if (dataInicio && dataFim < dataInicio) {
      erro = 'O fim não pode ser antes do início';
    } else if (
      dataInicio &&
      regra?.maximoDias &&
      diasEntre(dataInicio, dataFim) > regra.maximoDias
    ) {
      erro = `Este tipo vai até ${regra.maximoDias} dia(s)`;
    }
    this.erroFim.set(erro);
    // Mantém os erros do datepicker, como texto que não é data.
    const outros = { ...controle.errors };
    delete outros['fim'];
    controle.setErrors(
      erro ? { ...outros, fim: true } : Object.keys(outros).length ? outros : null,
    );
  }

  protected salvar(): void {
    if (this.form.disabled) {
      return;
    }
    this.validarFim();
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const id = this.id();
    const valor = this.form.getRawValue();
    const corpo = semVazios({
      vinculoId: id ? undefined : valor.vinculoId,
      tipo: valor.tipo,
      cid: valor.cid,
      dataInicio: dataIso(valor.dataInicio),
      dataFim: dataIso(valor.dataFim),
      observacao: valor.observacao,
    }) as Partial<Afastamento>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Afastamento atualizado' : 'Afastamento cadastrado');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
