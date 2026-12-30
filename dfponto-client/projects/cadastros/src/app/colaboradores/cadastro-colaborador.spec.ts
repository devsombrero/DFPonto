import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNativeDateAdapter } from '@angular/material/core';
import { provideRouter, Router } from '@angular/router';
import { API_URL, Notificacao } from '@dfponto/shared';
import { CadastroColaborador } from './cadastro-colaborador';

describe('CadastroColaborador', () => {
  let fixture: ComponentFixture<CadastroColaborador>;
  let componente: CadastroColaborador;
  let http: HttpTestingController;
  const notificacao = { sucesso: vi.fn(), erro: vi.fn() };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CadastroColaborador],
      providers: [
        provideRouter([]),
        provideNativeDateAdapter(),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: API_URL, useValue: '' },
        { provide: Notificacao, useValue: notificacao },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(CadastroColaborador);
    componente = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const acesso = () =>
    componente as unknown as {
      enviarDadosPessoais(): void;
      enviarContatos(): void;
      finalizar(): void;
    };

  it('não envia dados pessoais sem nome e CPF válidos', () => {
    acesso().enviarDadosPessoais();
    http.expectNone('/api/v1/colaboradores');
  });

  it('inicia o rascunho e envia os dados pessoais no formato do msTrabalhador', () => {
    const grupos = (
      componente as unknown as { grupos: { dadosPessoais: { patchValue(v: object): void } } }
    ).grupos;
    grupos.dadosPessoais.patchValue({
      nome: 'Ana Souza',
      cpf: '52998224725',
      dataNascimento: new Date(1990, 4, 20),
      mae: 'Maria',
    });
    acesso().enviarDadosPessoais();
    http.expectOne({ method: 'POST', url: '/api/v1/colaboradores' }).flush({
      cadastroId: 'c1',
      etapaCadastro: 'DADOS_PESSOAIS',
    });
    const req = http.expectOne({ method: 'PATCH', url: '/api/v1/colaboradores/dados-pessoais' });
    expect(req.request.body).toEqual({
      cadastroId: 'c1',
      nome: 'Ana Souza',
      cpf: { cpf: '52998224725' },
      dataNascimento: '1990-05-20',
      nacionalidade: 'Brasileira',
      filiacao: { mae: 'Maria' },
    });
    req.flush({ cadastroId: 'c1', etapaCadastro: 'CONTATOS' });

    acesso().enviarContatos();
    const contatos = http.expectOne({ method: 'PATCH', url: '/api/v1/colaboradores/contatos' });
    expect(contatos.request.body).toEqual({ cadastroId: 'c1', contatos: {} });
    contatos.flush({});
  });

  it('etapa alterada depois de gravada volta a ficar pendente', () => {
    const interno = componente as unknown as {
      grupos: { endereco: { patchValue(v: object): void } };
      stepper(): { steps: { get(i: number): { completed: boolean } } };
    };
    interno.stepper().steps.get(2).completed = true;
    interno.grupos.endereco.patchValue({ cep: '123' });
    expect(interno.stepper().steps.get(2).completed).toBe(false);
  });

  it('volta para a lista ao finalizar', () => {
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    (componente as unknown as { cadastroId: { set(v: string): void } }).cadastroId.set('c1');
    acesso().finalizar();
    http.expectOne({ method: 'PATCH', url: '/api/v1/colaboradores/finalizacao' }).flush({});
    expect(notificacao.sucesso).toHaveBeenCalledWith('Colaborador cadastrado');
    expect(navegar).toHaveBeenCalled();
  });
});
