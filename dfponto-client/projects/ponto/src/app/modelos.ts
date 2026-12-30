export type OrigemMarcacao = 'REP' | 'WEB' | 'MOBILE' | 'AJUSTE';

export interface Marcacao {
  id: string;
  vinculoId: string;
  dataHora: string;
  origem: OrigemMarcacao;
  nsr: number;
  status: 'VALIDA' | 'DESCONSIDERADA';
  justificativa?: string;
  motivoDesconsideracao?: string;
}

export interface NovaMarcacao {
  vinculoId: string;
  dataHora: string;
  origem: OrigemMarcacao;
  justificativa?: string;
}

export interface Apuracao {
  id: string;
  vinculoId: string;
  data: string;
  marcacoes: string[];
  minutosPrevistos: number;
  minutosTrabalhados: number;
  minutosExtras: number;
  minutosAtraso: number;
  saldoMinutos: number;
  situacao: 'NORMAL' | 'FALTA' | 'FOLGA' | 'AFASTADO' | 'FERIAS';
  inconsistente: boolean;
}

export type TipoLancamento = 'CREDITO' | 'DEBITO' | 'AJUSTE' | 'COMPENSACAO' | 'PAGAMENTO';

export interface Lancamento {
  id: string;
  vinculoId: string;
  data: string;
  tipo: TipoLancamento;
  minutos: number;
  origem: 'AUTOMATICA' | 'MANUAL';
  apuracaoId?: string;
  justificativa?: string;
}

export interface NovoLancamento {
  vinculoId: string;
  data: string;
  tipo: TipoLancamento;
  minutos: number;
  justificativa: string;
}

export interface Extrato {
  vinculoId: string;
  dataInicio: string;
  dataFim: string;
  saldoAnterior: number;
  lancamentos: { lancamento: Lancamento; saldoAcumulado: number }[];
  saldoFinal: number;
}

export interface Saldo {
  vinculoId: string;
  saldoMinutos: number;
}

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

/** Vínculo e período escolhidos no filtro; datas em `yyyy-MM-dd`. */
export interface FiltroPeriodo {
  vinculoId: string;
  dataInicio?: string;
  dataFim?: string;
}

/** 90 → "1h30", -15 → "-0h15"; com `sinal`, positivos ganham "+". */
export function horas(minutos: number | null | undefined, sinal = false): string {
  if (minutos === null || minutos === undefined) {
    return '';
  }
  const absoluto = Math.abs(minutos);
  const prefixo = minutos < 0 ? '-' : sinal && minutos > 0 ? '+' : '';
  return `${prefixo}${Math.floor(absoluto / 60)}h${String(absoluto % 60).padStart(2, '0')}`;
}

/** Dias corridos entre duas datas `yyyy-MM-dd`, contando as duas pontas. */
export function diasNoPeriodo(inicio: string, fim: string): number {
  return Math.round((Date.parse(fim) - Date.parse(inicio)) / 86_400_000) + 1;
}
