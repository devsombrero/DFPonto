import { FormBuilder, Validators } from '@angular/forms';
import { dataIso, dataLocal } from '@dfponto/shared';
import { Colaborador } from '../modelos';

/** Grupos de formulário usados tanto no cadastro em etapas quanto na edição. */
export function gruposColaborador(fb: FormBuilder) {
  return {
    dadosPessoais: fb.group({
      nome: ['', Validators.required],
      nomeSocial: [''],
      cpf: ['', [Validators.required, Validators.pattern(/^\d{11}$/)]],
      pisPasep: ['', Validators.pattern(/^\d{11}$/)],
      rgNumero: [''],
      rgOrgaoEmissor: [''],
      rgUf: ['', Validators.pattern(/^[A-Z]{2}$/)],
      dataNascimento: [null as Date | null],
      sexo: [''],
      estadoCivil: [''],
      nacionalidade: ['Brasileira'],
      mae: [''],
      pai: [''],
    }),
    contatos: fb.nonNullable.group({
      emailCorporativo: ['', Validators.email],
      emailPessoal: ['', Validators.email],
      celular: [''],
      telefone: [''],
    }),
    endereco: fb.nonNullable.group({
      cep: ['', Validators.pattern(/^\d{8}$/)],
      logradouro: [''],
      numero: [''],
      complemento: [''],
      bairro: [''],
      cidade: [''],
      uf: ['', Validators.pattern(/^[A-Z]{2}$/)],
    }),
    documentos: fb.nonNullable.group({
      ctpsNumero: [''],
      ctpsSerie: [''],
      cnhNumero: [''],
      reservista: [''],
      tituloEleitor: [''],
    }),
  };
}

export type GruposColaborador = ReturnType<typeof gruposColaborador>;
type ValorDadosPessoais = ReturnType<GruposColaborador['dadosPessoais']['getRawValue']>;

/** Converte o formulário de dados pessoais para o formato aninhado do msTrabalhador. */
export function corpoDadosPessoais(v: ValorDadosPessoais) {
  return {
    nome: v.nome,
    nomeSocial: v.nomeSocial,
    cpf: { cpf: v.cpf },
    pisPasep: v.pisPasep ? { pisPasep: v.pisPasep } : undefined,
    rg: { numero: v.rgNumero, orgaoEmissor: v.rgOrgaoEmissor, uf: v.rgUf },
    dataNascimento: dataIso(v.dataNascimento),
    sexo: v.sexo,
    estadoCivil: v.estadoCivil,
    nacionalidade: v.nacionalidade,
    filiacao: { mae: v.mae, pai: v.pai },
  };
}

/** Preenche os grupos a partir de um colaborador retornado pela API. */
export function preencherColaborador(grupos: GruposColaborador, c: Colaborador): void {
  grupos.dadosPessoais.patchValue({
    nome: c.nome,
    nomeSocial: c.nomeSocial ?? '',
    cpf: c.cpf?.cpf ?? '',
    pisPasep: c.pisPasep?.pisPasep ?? '',
    rgNumero: c.rg?.numero ?? '',
    rgOrgaoEmissor: c.rg?.orgaoEmissor ?? '',
    rgUf: c.rg?.uf ?? '',
    dataNascimento: dataLocal(c.dataNascimento),
    sexo: c.sexo ?? '',
    estadoCivil: c.estadoCivil ?? '',
    nacionalidade: c.nacionalidade ?? '',
    mae: c.filiacao?.mae ?? '',
    pai: c.filiacao?.pai ?? '',
  });
  grupos.contatos.patchValue(c.contatos ?? {});
  grupos.endereco.patchValue(c.endereco ?? {});
  grupos.documentos.patchValue(c.documentos ?? {});
}

export const SEXOS = [
  { valor: 'F', rotulo: 'Feminino' },
  { valor: 'M', rotulo: 'Masculino' },
  { valor: 'O', rotulo: 'Outro' },
];

export const ESTADOS_CIVIS = [
  { valor: 'SOLTEIRO', rotulo: 'Solteiro(a)' },
  { valor: 'CASADO', rotulo: 'Casado(a)' },
  { valor: 'DIVORCIADO', rotulo: 'Divorciado(a)' },
  { valor: 'VIUVO', rotulo: 'Viúvo(a)' },
];
