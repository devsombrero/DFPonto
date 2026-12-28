export type DiaSemana =
  'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export interface DiaJornada {
  diaSemana: DiaSemana;
  folga: boolean;
  entrada?: string;
  saidaIntervalo?: string;
  retornoIntervalo?: string;
  saida?: string;
  cargaDiariaMinutos?: number;
}

export interface Jornada {
  id: string;
  descricao: string;
  toleranciaMinutos: number;
  dias: DiaJornada[];
  cargaSemanalMinutos?: number;
}

export interface Escala {
  id: string;
  vinculoId: string;
  jornadaId: string;
  dataInicio: string;
  dataFim?: string;
}

/** Somente o que a escala precisa do vínculo. */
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

export const DIAS: { dia: DiaSemana; rotulo: string }[] = [
  { dia: 'MONDAY', rotulo: 'Segunda' },
  { dia: 'TUESDAY', rotulo: 'Terça' },
  { dia: 'WEDNESDAY', rotulo: 'Quarta' },
  { dia: 'THURSDAY', rotulo: 'Quinta' },
  { dia: 'FRIDAY', rotulo: 'Sexta' },
  { dia: 'SATURDAY', rotulo: 'Sábado' },
  { dia: 'SUNDAY', rotulo: 'Domingo' },
];

/** 2640 → "44h00". */
export function horas(minutos: number | null | undefined): string | undefined {
  if (minutos === null || minutos === undefined) {
    return undefined;
  }
  return `${Math.floor(minutos / 60)}h${String(minutos % 60).padStart(2, '0')}`;
}
