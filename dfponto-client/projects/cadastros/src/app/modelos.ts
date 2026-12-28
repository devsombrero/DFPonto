export type Status = 'ATIVO' | 'INATIVO';
export type StatusEmpresa = 'ATIVA' | 'INATIVA';
export type StatusVinculo = 'ATIVO' | 'AFASTADO' | 'DESLIGADO';
export type TipoContrato =
  'INDETERMINADO' | 'DETERMINADO' | 'EXPERIENCIA' | 'INTERMITENTE' | 'APRENDIZ';
export type Sexo = 'M' | 'F' | 'O';
export type EstadoCivil = 'SOLTEIRO' | 'CASADO' | 'DIVORCIADO' | 'VIUVO';
export type EtapaCadastro =
  'DADOS_PESSOAIS' | 'CONTATOS' | 'ENDERECOS' | 'DOCUMENTOS' | 'FOTO' | 'FINALIZADO';

export interface Endereco {
  cep: string;
  logradouro: string;
  numero: string;
  complemento?: string;
  bairro: string;
  cidade: string;
  uf: string;
}

export interface Empresa {
  id: string;
  razaoSocial: string;
  nomeFantasia?: string;
  cnpj: string;
  inscricaoEstadual?: string;
  email: string;
  telefone: string;
  endereco: Endereco;
  status: StatusEmpresa;
}

export interface Cargo {
  id: string;
  nome: string;
  cbo: string;
  descricao?: string;
  nivel?: string;
  status: Status;
}

export interface Departamento {
  id: string;
  nome: string;
  codigo: string;
  descricao?: string;
  centroCusto?: string;
  status: Status;
}

export interface Vinculo {
  id: string;
  trabalhadorId: string;
  empresaId: string;
  cargoId: string;
  departamentoId: string;
  matricula: string;
  tipoContrato: TipoContrato;
  dataAdmissao: string;
  dataFimPrevista?: string;
  salario: number;
  cargaHorariaSemanal: number;
  dataDemissao?: string;
  motivoDesligamento?: string;
  status: StatusVinculo;
}

export interface Desligamento {
  dataDemissao: string;
  motivoDesligamento: string;
}

export interface Contatos {
  emailCorporativo?: string;
  emailPessoal?: string;
  celular?: string;
  telefone?: string;
}

export interface Documentos {
  ctpsNumero?: string;
  ctpsSerie?: string;
  cnhNumero?: string;
  reservista?: string;
  tituloEleitor?: string;
}

export interface Colaborador {
  id: string;
  matricula?: string;
  nome: string;
  nomeSocial?: string;
  cpf?: { cpf: string };
  rg?: { numero?: string; orgaoEmissor?: string; uf?: string };
  pisPasep?: { pisPasep: string };
  dataNascimento?: string;
  sexo?: Sexo;
  estadoCivil?: EstadoCivil;
  nacionalidade?: string;
  filiacao?: { mae?: string; pai?: string };
  contatos?: Contatos;
  endereco?: Partial<Endereco>;
  documentos?: Documentos;
  status?: Status;
}

export interface RetornoEtapa {
  cadastroId: string;
  etapaCadastro: EtapaCadastro;
}

export const TIPOS_CONTRATO: { valor: TipoContrato; rotulo: string }[] = [
  { valor: 'INDETERMINADO', rotulo: 'Prazo indeterminado' },
  { valor: 'DETERMINADO', rotulo: 'Prazo determinado (até 2 anos)' },
  { valor: 'EXPERIENCIA', rotulo: 'Experiência (até 90 dias)' },
  { valor: 'INTERMITENTE', rotulo: 'Intermitente' },
  { valor: 'APRENDIZ', rotulo: 'Aprendiz' },
];

export const exigeDataFim = (tipo: TipoContrato | null | undefined) =>
  tipo === 'DETERMINADO' || tipo === 'EXPERIENCIA';
