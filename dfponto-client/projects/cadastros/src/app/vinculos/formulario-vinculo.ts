import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CabecalhoPagina, dataIso, dataLocal, Notificacao, semVazios } from '@dfponto/shared';
import { forkJoin } from 'rxjs';
import { CargoApi, ColaboradorApi, DepartamentoApi, EmpresaApi, VinculoApi } from '../api';
import { exigeDataFim, TIPOS_CONTRATO, TipoContrato, Vinculo } from '../modelos';

interface Opcao {
  id: string;
  rotulo: string;
}

@Component({
  selector: 'dfp-formulario-vinculo',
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
  templateUrl: './formulario-vinculo.html',
  styleUrl: '../formulario.scss',
})
export class FormularioVinculo implements OnInit {
  private readonly api = inject(VinculoApi);
  private readonly colaboradores = inject(ColaboradorApi);
  private readonly empresas = inject(EmpresaApi);
  private readonly cargos = inject(CargoApi);
  private readonly departamentos = inject(DepartamentoApi);
  private readonly notificacao = inject(Notificacao);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly id = input<string>();
  protected readonly tipos = TIPOS_CONTRATO;
  protected readonly salvando = signal(false);
  protected readonly desligado = signal(false);
  protected readonly opcoes = signal<
    Record<'colaboradores' | 'empresas' | 'cargos' | 'departamentos', Opcao[]>
  >({
    colaboradores: [],
    empresas: [],
    cargos: [],
    departamentos: [],
  });

  protected readonly form = inject(FormBuilder).group({
    trabalhadorId: ['', Validators.required],
    empresaId: ['', Validators.required],
    cargoId: ['', Validators.required],
    departamentoId: ['', Validators.required],
    matricula: ['', [Validators.required, Validators.maxLength(20)]],
    tipoContrato: ['INDETERMINADO' as TipoContrato, Validators.required],
    dataAdmissao: [null as Date | null, Validators.required],
    dataFimPrevista: [null as Date | null],
    salario: [null as number | null, [Validators.required, Validators.min(0.01)]],
    cargaHorariaSemanal: [
      2640 as number | null,
      [Validators.required, Validators.min(1), Validators.max(2640)],
    ],
  });

  private readonly tipo = toSignal(this.form.controls.tipoContrato.valueChanges, {
    initialValue: this.form.controls.tipoContrato.value,
  });
  protected readonly precisaDataFim = computed(() => exigeDataFim(this.tipo()));

  ngOnInit(): void {
    forkJoin([
      this.colaboradores.listar(0, 100),
      this.empresas.listar(0, 100),
      this.cargos.listar(0, 100, { status: 'ATIVO' }),
      this.departamentos.listar(0, 100, { status: 'ATIVO' }),
    ]).subscribe({
      next: ([colaboradores, empresas, cargos, departamentos]) =>
        this.opcoes.set({
          colaboradores: colaboradores.conteudo.map((c) => ({ id: c.id, rotulo: c.nome })),
          empresas: empresas.conteudo
            .filter((e) => e.status === 'ATIVA')
            .map((e) => ({ id: e.id, rotulo: e.nomeFantasia || e.razaoSocial })),
          cargos: cargos.conteudo.map((c) => ({ id: c.id, rotulo: `${c.nome} (${c.cbo})` })),
          departamentos: departamentos.conteudo.map((d) => ({
            id: d.id,
            rotulo: `${d.codigo} - ${d.nome}`,
          })),
        }),
      error: (erro) => this.notificacao.erro(erro),
    });

    const id = this.id();
    if (id) {
      this.api.buscar(id).subscribe({
        next: (vinculo) => this.preencher(vinculo),
        error: (erro) => this.notificacao.erro(erro),
      });
    }
  }

  private preencher(vinculo: Vinculo): void {
    this.form.patchValue({
      ...vinculo,
      dataAdmissao: dataLocal(vinculo.dataAdmissao),
      dataFimPrevista: dataLocal(vinculo.dataFimPrevista),
    });
    // O msVinculoTrabalhador não troca colaborador nem empresa de um vínculo existente.
    this.form.controls.trabalhadorId.disable();
    this.form.controls.empresaId.disable();
    if (vinculo.status === 'DESLIGADO') {
      this.desligado.set(true);
      this.form.disable();
    }
  }

  protected salvar(): void {
    if (this.precisaDataFim() && !this.form.controls.dataFimPrevista.value) {
      this.form.controls.dataFimPrevista.setErrors({ required: true });
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const id = this.id();
    const valor = this.form.getRawValue();
    const corpo = semVazios({
      ...valor,
      trabalhadorId: id ? undefined : valor.trabalhadorId,
      empresaId: id ? undefined : valor.empresaId,
      dataAdmissao: dataIso(valor.dataAdmissao),
      dataFimPrevista: this.precisaDataFim() ? dataIso(valor.dataFimPrevista) : undefined,
    }) as unknown as Partial<Vinculo>;
    this.salvando.set(true);
    (id ? this.api.atualizar(id, corpo) : this.api.cadastrar(corpo)).subscribe({
      next: () => {
        this.notificacao.sucesso(id ? 'Vínculo atualizado' : 'Vínculo cadastrado');
        this.router.navigate(['..'], { relativeTo: this.rota });
      },
      error: (erro) => {
        this.salvando.set(false);
        this.notificacao.erro(erro);
      },
    });
  }
}
