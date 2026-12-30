export type TipoAfastamento =
  | 'ATESTADO_MEDICO'
  | 'AUXILIO_DOENCA'
  | 'ACIDENTE_TRABALHO'
  | 'LICENCA_MATERNIDADE'
  | 'LICENCA_PATERNIDADE'
  | 'LICENCA_CASAMENTO'
  | 'LICENCA_NOJO'
  | 'DOACAO_SANGUE'
  | 'SERVICO_MILITAR'
  | 'OUTROS';

/** Espelha `TipoAfastamento` do msAfastamento: limite de dias e se a data de fim é obrigatória. */
export const TIPOS_AFASTAMENTO: Record<
  TipoAfastamento,
  { rotulo: string; maximoDias: number | null; exigeFim: boolean }
> = {
  ATESTADO_MEDICO: { rotulo: 'Atestado médico', maximoDias: 15, exigeFim: true },
  AUXILIO_DOENCA: { rotulo: 'Auxílio-doença', maximoDias: null, exigeFim: false },
  ACIDENTE_TRABALHO: { rotulo: 'Acidente de trabalho', maximoDias: null, exigeFim: false },
  LICENCA_MATERNIDADE: { rotulo: 'Licença-maternidade', maximoDias: 120, exigeFim: true },
  LICENCA_PATERNIDADE: { rotulo: 'Licença-paternidade', maximoDias: 5, exigeFim: true },
  LICENCA_CASAMENTO: { rotulo: 'Licença casamento', maximoDias: 3, exigeFim: true },
  LICENCA_NOJO: { rotulo: 'Licença nojo', maximoDias: 2, exigeFim: true },
  DOACAO_SANGUE: { rotulo: 'Doação de sangue', maximoDias: 1, exigeFim: true },
  SERVICO_MILITAR: { rotulo: 'Serviço militar', maximoDias: null, exigeFim: false },
  OUTROS: { rotulo: 'Outros', maximoDias: null, exigeFim: true },
};

export interface Afastamento {
  id: string;
  vinculoId: string;
  tipo: TipoAfastamento;
  dataInicio: string;
  dataFim?: string;
  cid?: string;
  observacao?: string;
  status: 'ATIVO' | 'CANCELADO';
  motivoCancelamento?: string;
}

export interface Ferias {
  id: string;
  vinculoId: string;
  periodoAquisitivoInicio: string;
  periodoAquisitivoFim: string;
  dataInicio: string;
  dataFim: string;
  dias: number;
  diasAbono?: number;
  observacao?: string;
  status: 'PROGRAMADA' | 'CANCELADA';
  motivoCancelamento?: string;
}

export const FERIAS = { diasMinimos: 5, diasDireito: 30, abonoMaximo: 10 };

export interface Vinculo {
  id: string;
  matricula: string;
  trabalhadorId: string;
  empresaId: string;
  status: 'ATIVO' | 'AFASTADO' | 'DESLIGADO';
}

export interface Colaborador {
  id: string;
  nome: string;
}

export interface Empresa {
  id: string;
  razaoSocial: string;
  nomeFantasia?: string;
}

/** Dias corridos entre duas datas, contando as duas pontas. */
export function diasEntre(inicio: Date, fim: Date): number {
  const dia = (d: Date) => Date.UTC(d.getFullYear(), d.getMonth(), d.getDate());
  return Math.round((dia(fim) - dia(inicio)) / 86_400_000) + 1;
}
