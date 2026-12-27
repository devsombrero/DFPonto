export interface ItemMenu {
  rotulo: string;
  icone: string;
  rota: string;
}

export interface Dominio {
  nome: string;
  remoto: string;
  descricao: string;
  itens: ItemMenu[];
}

export const DOMINIOS: Dominio[] = [
  {
    nome: 'Cadastros',
    remoto: 'cadastros',
    descricao: 'Empregadores, cargos, departamentos, colaboradores e contratos.',
    itens: [
      { rotulo: 'Empresas', icone: 'domain', rota: '/cadastros/empresas' },
      { rotulo: 'Cargos', icone: 'work', rota: '/cadastros/cargos' },
      { rotulo: 'Departamentos', icone: 'account_tree', rota: '/cadastros/departamentos' },
      { rotulo: 'Colaboradores', icone: 'person', rota: '/cadastros/colaboradores' },
      { rotulo: 'Vínculos', icone: 'badge', rota: '/cadastros/vinculos' },
    ],
  },
  {
    nome: 'Jornadas',
    remoto: 'jornadas',
    descricao: 'Jornadas padrão e a escala que cada vínculo segue.',
    itens: [
      { rotulo: 'Jornadas', icone: 'schedule', rota: '/jornadas/jornadas' },
      { rotulo: 'Escalas', icone: 'calendar_month', rota: '/jornadas/escalas' },
    ],
  },
  {
    nome: 'Ponto',
    remoto: 'ponto',
    descricao: 'Batidas, cálculo diário e extrato do banco de horas.',
    itens: [
      { rotulo: 'Marcações', icone: 'fingerprint', rota: '/ponto/marcacoes' },
      { rotulo: 'Apuração diária', icone: 'calculate', rota: '/ponto/apuracoes' },
      { rotulo: 'Banco de horas', icone: 'savings', rota: '/ponto/banco-horas' },
    ],
  },
  {
    nome: 'Ausências',
    remoto: 'ausencias',
    descricao: 'Licenças, atestados e férias.',
    itens: [
      { rotulo: 'Afastamentos', icone: 'medical_services', rota: '/ausencias/afastamentos' },
      { rotulo: 'Férias', icone: 'beach_access', rota: '/ausencias/ferias' },
    ],
  },
];
